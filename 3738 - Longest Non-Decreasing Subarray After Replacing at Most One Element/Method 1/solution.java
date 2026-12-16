class Solution {
    public int longestSubarray(int[] nums) {
        int n = nums.length;
        int[] prefix = new int[n];
        int[] suffix = new int[n];

        int len = 1;
        prefix[0] = 1;
        for(int i = 1; i<n; i++) {
            if(nums[i]>=nums[i-1]) {
                len++;
            } else {
                len = 1;
            }
            prefix[i] = len;
        }
        suffix[n-1] = 1;
        len = 1;
        for(int i = n-2; i>=0; i--) {
            if(nums[i]<=nums[i+1]) {
                len++;
            } else {
                len = 1;
            }
            suffix[i] = len;
        }
        int ans = 1;

        for (int i = 0; i < n; i++) {
            ans = Math.max(ans, prefix[i]);
            ans = Math.max(ans, suffix[i]);
        }
        for(int i = 0; i<n; i++) {
           int left = (i > 0) ? prefix[i - 1] : 0;
           int right = (i < n - 1) ? suffix[i + 1] : 0;

            if (i > 0 && i < n - 1 &&
                nums[i - 1] <= nums[i + 1]) {
                ans = Math.max(ans, left + 1 + right);
            }

            ans = Math.max(ans, left + 1);
            ans = Math.max(ans, right + 1);
        }
        return ans;
    }
}