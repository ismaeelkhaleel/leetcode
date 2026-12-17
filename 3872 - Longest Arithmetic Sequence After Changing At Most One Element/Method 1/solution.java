class Solution {
    public int longestArithmetic(int[] nums) {
        int n = nums.length;
        int[] prefix = new int[n];
        int[] suffix = new int[n];
        Arrays.fill(prefix, 1);
        Arrays.fill(suffix, 1);
        prefix[1] = 2;
        suffix[n-2] = 2;
        for(int i = 2; i<n; i++) {
            if((nums[i]-nums[i-1])==(nums[i-1]-nums[i-2])) {
                prefix[i] = prefix[i-1] + 1;
            } else {
                prefix[i] = 2;
            }
        }
        for(int i = n-3; i>=0; i--) {
            if((nums[i]-nums[i+1])==(nums[i+1]-nums[i+2])) {
                suffix[i] = suffix[i+1] + 1;
            } else {
                suffix[i] = 2;
            }
        }
        int ans = 0;
        for(int i = 0; i<n; i++) {
            ans = Math.max(ans, prefix[i]);
            ans = Math.max(ans, suffix[i]);
        }
        for(int i = 0; i<n; i++) {
            int left = i>0?prefix[i-1] : 0;
            int right = i<n-1?suffix[i+1]:0;
            
            ans = Math.max(ans, left+1);
            ans = Math.max(ans, right+1);
            if(i > 1 && i < n-2) {
                long leftDiff = (long) nums[i-1] - nums[i-2];
                long rightDiff = (long) nums[i+2] - nums[i+1];
                if (i > 0 && i < n - 1) {
                    if (i == 0 || i == n - 1) continue;
                    if (left >= 2 && right >= 2) {
                        long d = (long) nums[i + 1] - nums[i - 2];
                        if (d % 3 == 0) {
                            long diff = d / 3;
                            if ((long) nums[i - 1] - nums[i - 2] == diff && (long) nums[i + 2] - nums[i + 1] == diff) {
                                ans = Math.max(ans, left + 1 + right);
                            }
                        }
                    }
                }
            }

            // Extend a left arithmetic segment by changing nums[i]
            if (i >= 2 && i < n - 1) {
                long d = (long) nums[i - 1] - nums[i - 2];

                if ((long) nums[i + 1] - nums[i - 1] == 2 * d) {
                    ans = Math.max(ans, left + 1 + 1);
                }
            }

            // Extend a right arithmetic segment by changing nums[i]
            if (i > 0 && i + 2 < n) {
                long d = (long) nums[i + 2] - nums[i + 1];

                if ((long) nums[i + 1] - nums[i - 1] == 2 * d) {
                    ans = Math.max(ans, 1 + right + 1);
                }
            }
        }
        return ans;
    }
}