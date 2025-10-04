package com.sky.utils;

public class Bubblesort {

    /**
     * @param arr 冒泡排序
     * 设置布尔值。跳出循环
     */
    public static void bubuleSort(int[] nums){

        for(int i=0;i<nums.length;i++){
            boolean flag=false;
            for(int j=0;j<nums.length-1-i;i++){
                if(nums[j]>nums[j+1]){
                    int tmp=nums[j];
                    nums[j]=nums[j+1];
                    nums[j+1]=tmp;
                    flag=true;
                }
                if(!flag)break;
            }
        }
    }

    /**
     * @param arr 选择排序：从未排序数组中找出最小值替换
     */
    public static void selectSort(int[] arr) {
        int n=arr.length;
        for(int i=0;i<n-1;i++){
            int minVal=i;
            for(int j=i;j<n;j++){
                if(arr[minVal]>arr[j]){
                    minVal=j;
                }
            }
            if(minVal!=i){
                int tmp=arr[i];
                arr[i]=arr[minVal];
                arr[minVal]=arr[i];
            }
        }

    }

    /**
     * @param arr 直接插入排序
     */
    public static void insertSort(int[] arr) {
        for(int i=1;i<arr.length;i++){
            int val=arr[i],j=i;
            while(j>0 && val<arr[j-1]){
                arr[j]=arr[j-1];
                j--;
            }
            arr[j]=val;
        }

    }

    /**
     * @param arr 希尔排序
     */
    public static void shellSort(int[] arr) {
        int n=arr.length;
        for(int gap=n/2;gap>0;gap--){
            for(int i=gap;i<n;i++){
                int tmp=arr[i];
                int j=i;
                while(j>=gap&&arr[j-gap]>tmp){
                    arr[j]=arr[j-gap];
                    j-=gap;
                }
                arr[j]=tmp;
            }
        }

    }

    public class quickSort{
        public static void quickSort(int[] arr,int left,int right){
            if(left<right){
                int pivot=partition(arr,left,right);
                quickSort(arr,left,pivot-1);
                quickSort(arr,pivot+1,right);
            }
        }

        private static int partition(int[] arr,int left,int right){
            int pivot=arr[right];
            int i=left-1;
            for(int j=left;j<right;j++){
                if(arr[j]<=pivot){
                    i++;
                }
            }
            swap(arr,i+1,right);
            return i+1;
        }
        private static void swap(int[] arr, int i, int j){
            int tmp=arr[i];
            arr[i]=arr[j];
            arr[j]=tmp;
        }
    }

    public static void mergeSort(int[] arr) {
        

    }
}
