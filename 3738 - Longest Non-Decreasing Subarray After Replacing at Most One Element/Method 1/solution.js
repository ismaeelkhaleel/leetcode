/**
 * @param {number[]} nums
 * @return {number}
 */
var longestSubarray = function(nums) {
    let n = nums.length;
    let prefix = new Array(n).fill(1);
    let suffix = new Array(n).fill(1);
    for(let i = 1; i<n; i++) {
        if(nums[i]>=nums[i-1]) {
            prefix[i] = 1 + prefix[i-1];
        }
    }
    for(let i = n-2; i>=0; i--) {
        if(nums[i]<=nums[i+1]) {
            suffix[i] = 1 + suffix[i+1];
        }
    }
    let ans = 1;
    for(let i = 0; i<n; i++) {
        ans = Math.max(ans, prefix[i]);
        ans = Math.max(ans, suffix[i]);
    }

    for(let i = 0; i<n; i++) {
        let left = (i>0) ? prefix[i-1] : 0;
        let right = (i<n-1) ? suffix[i+1] : 0;
        if(i>0 && i<n-1 && nums[i-1]<=nums[i+1]) {
            ans = Math.max(ans, left+1+right);
        }
        ans = Math.max(left+1, ans);
        ans = Math.max(right+1, ans);
    }
    return ans;
};