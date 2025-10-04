package com.hmdp.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.hmdp.constant.JwtClaimsConstant;
import com.hmdp.dto.LoginFormDTO;
import com.hmdp.dto.PageResult;
import com.hmdp.dto.Result;
import com.hmdp.dto.TokenDTO;
import com.hmdp.dto.UserDTO;
import com.hmdp.entity.User;
import com.hmdp.mapper.UserMapper;
import com.hmdp.properties.JwtProperties;
import com.hmdp.service.IUserService;
import com.hmdp.utils.JwtUtil;
import com.hmdp.utils.RegexUtils;
import com.hmdp.utils.UserHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.BitFieldSubCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.hmdp.constant.SystemConstants.USER_NICK_NAME_PREFIX;
import static com.hmdp.utils.RedisConstants.*;

@Service
@Slf4j // 补充日志注解，便于调试
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private JwtProperties jwtProperties;
    @Autowired
    private UserMapper userMapper;

    // 发送验证码逻辑（无需修改，保持原样）
    @Override
    public Result sendCode(String phone, HttpSession session) {
        // 1.校验手机号
        if (RegexUtils.isPhoneInvalid(phone)) {
            return Result.fail("手机号格式错误！");
        }
        // 2.生成6位验证码
        String code = RandomUtil.randomNumbers(6);
        // 3.存入Redis（键：LOGIN_CODE_KEY+phone，过期时间：LOGIN_CODE_TTL分钟）
        stringRedisTemplate.opsForValue().set(
                LOGIN_CODE_KEY + phone,
                code,
                LOGIN_CODE_TTL,
                TimeUnit.MINUTES
        );
        // 4.模拟发送验证码（实际项目替换为短信服务商API）
        log.debug("向手机号【{}】发送验证码：{}", phone, code);
        return Result.ok();
    }

    // ------------------- 核心修改：登录生成双token -------------------
    @Override
    public Result login(LoginFormDTO loginForm, HttpSession session) {
        // 1.校验手机号
        String phone = loginForm.getPhone();
        if (RegexUtils.isPhoneInvalid(phone)) {
            return Result.fail("手机号格式错误！");
        }

        // 2.校验验证码（注释仅用于测试，正式环境需打开）
        String cacheCode = stringRedisTemplate.opsForValue().get(LOGIN_CODE_KEY + phone);
        String inputCode = loginForm.getCode();
        if (cacheCode == null || !cacheCode.equals(inputCode)) {
            return Result.fail("验证码错误或已过期");
        }

        // 3.查询用户（手机号不存在则创建）
        User user = query().eq("phone", phone).one();
        if (user == null) {
            user = createUserWithPhone(phone);
        }

        // 4.生成双token（accessToken + refreshToken）
        TokenDTO tokenDTO = generateDualToken(user);

        // 5.将用户信息存入Redis（键：LOGIN_USER_KEY+userId，值：UserDTO的Hash结构）
        // 目的：后续通过userId快速获取用户信息，避免解析JWT后重复查库
        UserDTO userDTO = BeanUtil.copyProperties(user, UserDTO.class);
        Map<String, Object> userMap = BeanUtil.beanToMap(
                userDTO,
                new HashMap<>(),
                CopyOptions.create()
                        .setIgnoreNullValue(true) // 忽略null值
                        .setFieldValueEditor((fieldName, fieldValue) -> fieldValue.toString()) // 转为字符串（避免Redis存储类型问题）
        );
        String userRedisKey = LOGIN_USER_KEY + user.getId();
        stringRedisTemplate.opsForHash().putAll(userRedisKey, userMap);
        // 设置Redis过期时间（与refreshToken一致，避免内存泄漏）
        stringRedisTemplate.expire(userRedisKey, jwtProperties.getRefreshTtl(), TimeUnit.MILLISECONDS);

        // 6.返回双token给前端
        return Result.ok(tokenDTO);
    }

    // ------------------- 新增：刷新令牌接口 -------------------

    public Result refreshToken(String refreshToken) {
        try {
            // 1.解析refreshToken（用刷新令牌密钥）
            Map<String, Object> claims = JwtUtil.parseJWT(jwtProperties.getRefreshSecretKey(), refreshToken);
            Long userId = Long.valueOf(claims.get(JwtClaimsConstant.USER_ID).toString());

            // 2.校验用户是否存在（Redis中查询，避免查库）
            String userRedisKey = LOGIN_USER_KEY + userId;
            Boolean isUserExist = stringRedisTemplate.hasKey(userRedisKey);
            if (Boolean.FALSE.equals(isUserExist)) {
                return Result.fail("用户已退出登录，请重新登录");
            }

            // 3.查询用户信息（从库查询最新数据，或从Redis获取）
            User user = getById(userId);
            if (user == null) {
                return Result.fail("用户不存在");
            }

            // 4.生成新的双token（旧refreshToken仍有效，直到过期；也可加逻辑让旧token失效，需Redis存黑名单）
            TokenDTO newTokenDTO = generateDualToken(user);

            // 5.更新Redis中用户信息的过期时间（与新refreshToken一致）
            stringRedisTemplate.expire(userRedisKey, jwtProperties.getRefreshTtl(), TimeUnit.MILLISECONDS);

            return Result.ok(newTokenDTO);
        } catch (Exception e) {
            // refreshToken无效（过期、篡改），返回401
            return Result.fail("刷新令牌无效，请重新登录");
        }
    }

    // ------------------- 工具方法：生成双token -------------------
    private TokenDTO generateDualToken(User user) {
        // 1.封装JWT的自定义声明（仅存必要信息，避免token过大）
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID, user.getId());
        claims.put("nickName", user.getNickName()); // 可选，前端显示用户名

        // 2.生成accessToken（短期）
        String accessToken = JwtUtil.createJWT(
                jwtProperties.getAccessSecretKey(),
                jwtProperties.getAccessTtl(),
                claims
        );

        // 3.生成refreshToken（长期）
        String refreshToken = JwtUtil.createJWT(
                jwtProperties.getRefreshSecretKey(),
                jwtProperties.getRefreshTtl(),
                claims
        );

        // 4.封装为TokenDTO（过期时间转秒，给前端用）
        return new TokenDTO(
                accessToken,
                refreshToken,
                jwtProperties.getAccessTtl() / 1000, // 毫秒转秒
                jwtProperties.getRefreshTtl() / 1000
        );
    }

    // 以下方法无需修改（签到、分页查询、创建用户）
    @Override
    public Result sign() {
        Long userId = UserHolder.getUser().getId();
        LocalDateTime now = LocalDateTime.now();
        String key = USER_SIGN_KEY + userId + now.format(DateTimeFormatter.ofPattern(":yyyyMM"));
        int dayOfMonth = now.getDayOfMonth();
        stringRedisTemplate.opsForValue().setBit(key, dayOfMonth - 1, true);
        return Result.ok();
    }

    @Override
    public Result signCount() {
        Long userId = UserHolder.getUser().getId();
        LocalDateTime now = LocalDateTime.now();
        String key = USER_SIGN_KEY + userId + now.format(DateTimeFormatter.ofPattern(":yyyyMM"));
        int dayOfMonth = now.getDayOfMonth();

        List<Long> result = stringRedisTemplate.opsForValue().bitField(
                key,
                BitFieldSubCommands.create()
                        .get(BitFieldSubCommands.BitFieldType.unsigned(dayOfMonth)).valueAt(0)
        );
        if (result == null || result.isEmpty() || result.get(0) == 0) {
            return Result.ok(0);
        }

        Long signNum = result.get(0);
        int count = 0;
        while ((signNum & 1) == 1) {
            count++;
            signNum >>>= 1;
        }
        return Result.ok(count);
    }

    @Override
    public PageResult listByPage(int pageNo, int pageSize) {
        PageHelper.startPage(pageNo, pageSize);
        List<User> users = userMapper.selectAll();
        PageInfo<User> pageInfo = new PageInfo<>(users);
        return new PageResult(pageInfo.getTotal(), users);
    }

    private User createUserWithPhone(String phone) {
        User user = new User();
        user.setPhone(phone);
        user.setNickName(USER_NICK_NAME_PREFIX + RandomUtil.randomString(10));
        save(user);
        return user;
    }
}