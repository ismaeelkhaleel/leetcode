## 1. Intuition & Approach  

The problem asks for the **index** `i` (0‑based) that minimizes  

\[
\bigl| \text{average of the first } i+1 \text{ elements} \;-\; \text{average of the remaining elements} \bigr|
\]

If the right part is empty (i.e. `i = n‑1`) its average is defined as `0`.  
Both averages must be **integer division** (floor division) because the original statement works with integer arrays.

### Why prefix / suffix sums?  

* The average of a sub‑array can be expressed as `sum / length`.  
* Computing the sum of a sub‑array repeatedly would be *O(n²)*.  
* By storing **cumulative sums** (prefix sums) we can obtain any left‑hand sum in *O(1)*.  
* The right‑hand sum is simply `totalSum – leftSum`, so a second array (`suffixSum`) is optional – it is kept only for symmetry in the original code.

### Step‑by‑step plan  

1. **Total sum** of the whole array – needed for every right side.  
2. **Prefix sums**: `prefixSum[i] = nums[0] + … + nums[i]`.  
3. **Suffix sums** (optional): `suffixSum[i] = totalSum – prefixSum[i]`.  
4. Iterate over every possible split point `i`  
   * `leftAvg  = prefixSum[i] / (i+1)`  
   * `rightAvg = (i == n‑1) ? 0 : suffixSum[i] / (n-i-1)`  
   * Compute `absDiff = |leftAvg – rightAvg|`.  
   * Keep the smallest `absDiff` and its index.  
5. Return the stored index.

All operations are linear, and each average uses **integer division**, matching the problem’s definition.

---

## 2. Dry Run  

Take the classic test case  

```text
nums = [2, 5, 3, 9, 5, 3]
```

`n = 6`

| Step | Variable | Value / Explanation |
|------|----------|---------------------|
| **1** | `totalSum` | `2+5+3+9+5+3 = 27` |
| **2** | Build prefix & suffix | |
| i=0 | `sum` | `2` → `prefixSum[0]=2` |
|      | `suffixSum[0]` | `27‑2 = 25` |
| i=1 | `sum` | `2+5 = 7` → `prefixSum[1]=7` |
|      | `suffixSum[1]` | `27‑7 = 20` |
| i=2 | `sum` | `7+3 = 10` → `prefixSum[2]=10` |
|      | `suffixSum[2]` | `27‑10 = 17` |
| i=3 | `sum` | `10+9 = 19` → `prefixSum[3]=19` |
|      | `suffixSum[3]` | `27‑19 = 8` |
| i=4 | `sum` | `19+5 = 24` → `prefixSum[4]=24` |
|      | `suffixSum[4]` | `27‑24 = 3` |
| i=5 | `sum` | `24+3 = 27` → `prefixSum[5]=27` |
|      | `suffixSum[5]` | `27‑27 = 0` |

Now evaluate each split:

| i | leftAvg = `prefixSum[i]/(i+1)` | rightAvg = `suffixSum[i]/(n-i-1)` (0 if i=n‑1) | `absDiff` | minAbs so far | minIdx |
|---|-------------------------------|-----------------------------------------------|-----------|---------------|--------|
| 0 | `2/1 = 2`                     | `25/(5) = 5`                                   | `|2‑5| = 3` | 3 | 0 |
| 1 | `7/2 = 3`                     | `20/4 = 5`                                      | `|3‑5| = 2` | 2 | 1 |
| 2 | `10/3 = 3` (integer)          | `17/3 = 5`                                      | `|3‑5| = 2` | 2 (unchanged) | 1 (first occurrence) |
| 3 | `19/4 = 4`                    | `8/2 = 4`                                       | `|4‑4| = 0` | 0 | 3 |
| 4 | `24/5 = 4`                    | `3/1 = 3`                                       | `|4‑3| = 1` | 0 (still best) | 3 |
| 5 | `27/6 = 4`                    | `rightAvg = 0` (empty right side)               | `|4‑0| = 4` | 0 | 3 |

The smallest absolute difference is `0` at index `3`. The algorithm returns **3**, which matches the expected answer.

---

## 3. Complexity Analysis  

| Metric | Reason |
|--------|--------|
| **Time** | • One pass to compute `totalSum` → *O(n)*.<br>• One pass to fill `prefixSum` and `suffixSum` → *O(n)*.<br>• Final pass to evaluate each split → *O(n)*.<br>**Total:** *O(n)*. |
| **Space** | Two auxiliary long arrays of size `n` (`prefixSum`, `suffixSum`) → *O(n)* extra space. The algorithm could be reduced to *O(1)* by discarding `suffixSum` and using `totalSum - prefixSum[i]` on the fly, but the given implementation uses *O(n)*. |

The solution therefore runs in linear time with linear auxiliary memory, satisfying the constraints of the LeetCode problem **“Minimum Average Difference”**.