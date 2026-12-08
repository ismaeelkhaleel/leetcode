class Solution {
    public int minimumAverageDifference(int[] nums) {
        int n = nums.length;
        long[] prefixSum = new long[n];
        long[] suffixSum = new long[n];
        long totalSum = 0;
        for(int i = 0; i<n; i++) {
            totalSum += nums[i];
        }
        long sum = 0;
        for(int i = 0; i<n; i++) {
            sum += nums[i];
            prefixSum[i] = sum;
            suffixSum[i] = totalSum - sum;
        }

        int minIdx = 0;
        long minAbs = Long.MAX_VALUE;
        for(int i = 0; i<n; i++) {
            long leftAvg = prefixSum[i]/(i+1);
            long rightAvg = 0;
            if (i != n - 1) {
                rightAvg = suffixSum[i] / (n - i - 1);
            }
            long abs = Math.abs(rightAvg-leftAvg);
            if(minAbs>abs) {
                minIdx = i;
                minAbs = abs;
            }
        }
        return minIdx;
    }
}