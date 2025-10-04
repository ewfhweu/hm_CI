package com.hmdp;

import javax.swing.tree.TreeNode;

public class isValidBSTTest {
    public void heapSort(int[] nums){
        int n=nums.length;
        //构建大根堆
        for(int i=n/2-1;i>=0;i--){
            headify(nums,n,i);
        }
        //一次取出堆顶元素
        for(int i=n-1;i>0;i--){
            swap(nums,0,i);
            headify(nums,i,0);
        }
    }

    private void headify(int[] nums, int n, int i) {
        int largest=i;
        int left=2*i+1;
        int right=2*i+2;
        if(left<n&& nums[left]>nums[largest]) largest=left;
        if(right<n &&nums[right]>nums[largest]) largest=right;
        if(largest!=i){
            swap(nums,i,largest);
            headify(nums,n,largest);
        }
    }

    private void swap(int[] nums,int i,int j){
        int tmp=nums[j];
        nums[i]=nums[j];
        nums[j]=tmp;
    }



}
