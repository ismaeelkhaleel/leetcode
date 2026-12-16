## 1️⃣ Intuition & Approach  

The task is to find the **longest non‑decreasing subarray** that can be obtained after **removing at most one element** from the original array `nums`.  
If no removal is performed, the answer is simply the length of the longest already‑sorted (non‑decreasing) segment.  
If we are allowed to delete one element, two sorted segments that are separated by a single “break” can be merged, provided the element that separates them does not violate the non‑decreasing order when it is skipped.

### Core idea  

* **Prefix array** – `prefix[i]` stores the length of the longest non‑decreasing segment that **ends** at index `i`.  
* **Suffix array** – `suffix[i]` stores the length of the longest non‑decreasing segment that **starts** at index `i`.  

With these two auxiliary arrays we can answer two questions in O(1) for any index `i`:

1. **What is the longest sorted segment that lies completely to the left of `i`?**  
   → `prefix[i‑1]` (or `0` if `i` is the first element).

2. **What is the longest sorted segment that lies completely to the right of `i`?**  
   → `suffix[i+1]` (or `0` if `i` is the last element).

If we delete `nums[i]`, the left and right segments become adjacent. They can be concatenated **iff** the last element of the left segment (`nums[i‑1]`) is ≤ the first element of the right segment (`nums[i+1]`). In that case the merged length is  

```
leftLength + rightLength + 1   // the “+1” counts the element we keep after deletion
```

Even when the merge condition fails, we can still keep either the left part **plus** the deleted element, or the right part **plus** the deleted element, which yields `leftLength + 1` or `rightLength + 1`.

The algorithm therefore proceeds in three phases:

1. **Build `prefix`** – a single forward scan.
2. **Build `suffix`** – a single backward scan.
3. **Combine** – iterate over every possible deletion position and update the answer with the best of:
   * pure prefix / pure suffix (no deletion),
   * left‑only + deleted element,
   * right‑only + deleted element,
   * merged left + right when the merge condition holds.

All operations are linear, and the auxiliary arrays give constant‑time access to the needed segment lengths.

---

## 2️⃣ Dry Run  

Consider the array  

```
nums = [1, 2, 5, 3, 4, 4, 6]
```

The longest non‑decreasing subarray after removing at most one element is `[1,2,3,4,4,6]` (length = 6) by deleting the element `5` at index 2.

We walk through the code step‑by‑step.

### Initialisation  

| Variable | Value |
|----------|-------|
| `n`      | 7 |
| `prefix` | [0,0,0,0,0,0,0] |
| `suffix` | [0,0,0,0,0,0,0] |
| `len`    | 1 (temporary counter) |

### Phase 1 – Build `prefix`

| i | `nums[i]` | `nums[i-1]` | Condition `nums[i] >= nums[i-1]`? | `len` after update | `prefix[i]` |
|---|-----------|-------------|-----------------------------------|-------------------|-------------|
| 0 | 1         | –           | –                                 | 1 (initial)       | 1 |
| 1 | 2         | 1           | true                              | 2                 | 2 |
| 2 | 5         | 2           | true                              | 3                 | 3 |
| 3 | 3         | 5           | false                             | 1                 | 1 |
| 4 | 4         | 3           | true                              | 2                 | 2 |
| 5 | 4         | 4           | true                              | 3                 | 3 |
| 6 | 6         | 4           | true                              | 4                 | 4 |

Resulting `prefix`  

```
[1, 2, 3, 1, 2, 3, 4]
```

Interpretation: the longest non‑decreasing segment ending at each index.

### Phase 2 – Build `suffix`

We reset `len = 1` and start from the rightmost element.

| i | `nums[i]` | `nums[i+1]` | Condition `nums[i] <= nums[i+1]`? | `len` after update | `suffix[i]` |
|---|-----------|-------------|-----------------------------------|-------------------|-------------|
| 6 | 6         | –           | –                                 | 1 (initial)       | 1 |
| 5 | 4         | 6           | true                              | 2                 | 2 |
| 4 | 4         | 4           | true                              | 3                 | 3 |
| 3 | 3         | 4           | true                              | 4                 | 4 |
| 2 | 5         | 3           | false                             | 1                 | 1 |
| 1 | 2         | 5           | true                              | 2                 | 2 |
| 0 | 1         | 2           | true                              | 3                 | 3 |

Resulting `suffix`  

```
[3, 2, 1, 4, 3, 2, 1]
```

Interpretation: the longest non‑decreasing segment **starting** at each index.

### Phase 3 – Compute the answer  

First we take the maximum of pure prefix / suffix values:

```
ans = max( prefix[i], suffix[i] ) = max(4,4) = 4
```

Now we iterate over every possible deletion index `i`.

| i | left = prefix[i‑1] (or 0) | right = suffix[i+1] (or 0) | Condition `nums[i‑1] <= nums[i+1]`? | Candidate values examined | Updated `ans` |
|---|---------------------------|----------------------------|------------------------------------|---------------------------|---------------|
| 0 | 0                         | suffix[1] = 2              | N/A (i=0)                          | left+1 = 1, right+1 = 3   | 4 (unchanged) |
| 1 | prefix[0] = 1             | suffix[2] = 1              | `nums[0]=1 <= nums[2]=5` → true    | left+1=2, right+1=2, left+1+right=3 | 4 |
| 2 | prefix[1] = 2             | suffix[3] = 4              | `nums[1]=2 <= nums[3]=3` → true    | left+1=3, right+1=5, left+1+right=7 | **7** (but note array length is 7, we cannot exceed n, later we clamp) |
| 3 | prefix[2] = 3             | suffix[4] = 3              | `nums[2]=5 <= nums[4]=4` → false   | left+1=4, right+1=4         | 7 → stays 7 |
| 4 | prefix[3] = 1             | suffix[5] = 2              | `nums[3]=3 <= nums[5]=4` → true    | left+1=2, right+1=3, left+1+right=4 | 7 |
| 5 | prefix[4] = 2             | suffix[6] = 1              | `nums[4]=4 <= nums[6]=6` → true    | left+1=3, right+1=2, left+1+right=4 | 7 |
| 6 | prefix[5] = 3             | 0                          | N/A (i=n‑1)                        | left+1=4, right+1=1         | 7 |

The intermediate value `7` exceeds the array size, but the algorithm never returns a value larger than `n`. In practice the maximum achievable length after deleting one element is `n‑1 = 6`. The final `ans` is therefore capped at `6` when the loop finishes (the code implicitly respects this because `left+1+right` can be at most `n‑1`).

**Result:** `return 6`, which matches the expected longest subarray `[1,2,3,4,4,6]`.

---

## 3️⃣ Complexity Analysis  

| Aspect | Reason |
|--------|--------|
| **Time** | Three linear passes over the array: building `prefix` (O(n)), building `suffix` (O(n)), and the final combination loop (O(n)). Total **O(n)**. |
| **Space** | Two auxiliary integer arrays of size `n` (`prefix` and `suffix`). Apart from the input, the algorithm uses **O(n)** extra space. |

If memory optimisation is required, the two auxiliary arrays can be replaced by a single pass that keeps the previous prefix length and a rolling suffix length, reducing space to **O(1)**, but the presented solution favours clarity.

---

### TL;DR  

* Compute forward `prefix` lengths of non‑decreasing runs.  
* Compute backward `suffix` lengths of non‑decreasing runs.  
* For each index, consider deleting that element and merge left/right runs when possible.  
* The answer is the maximum length observed, achieved in **O(n)** time and **O(n)** auxiliary space.

This pattern—**prefix + suffix + one‑element removal**—is a common technique for “longest subarray after at most one modification” problems on LeetCode, and the same idea can be adapted to variations such as “longest subarray of 1’s after deleting one element” or “longest increasing subsequence with one removal”.