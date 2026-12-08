/**
 * @param {number[]} nums
 * @return {number}
 */
var minimumAverageDifference = function(nums) {
    let n = nums.length;
    let totalSum = 0;
    for(let i = 0; i<n; i++) {
        totalSum += nums[i];
    }
    let minIdx = 0;
    let minDiff = Infinity;
    let leftSum = 0;
    for(let i = 0; i<n; i++) {
        leftSum += nums[i];
        let leftAvg = Math.floor(leftSum / (i+1));
        let rightAvg = 0;
        if(i!=n-1) {
            rightAvg = Math.floor((totalSum-leftSum) / (n-i-1));
        }
        let abs = Math.abs(leftAvg-rightAvg);
        if(minDiff>abs) {
            minDiff = abs;
            minIdx = i;
        }
    }
    return minIdx;
};