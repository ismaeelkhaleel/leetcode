## 1️⃣ Intuition & Approach  

The task is to find the **maximum length of an arithmetic sub‑array** that can be obtained after **changing at most one element** of the given array `nums`.  
An arithmetic sub‑array is a contiguous segment where the difference between any two consecutive elements is constant.

The solution works in three logical phases:

| Phase | What we compute | Why it helps |
|------|----------------|--------------|
| **Prefix scan** | `prefix[i]` = length of the longest arithmetic sub‑array **ending** at index `i` (without any modification). | Knowing the left side of any index lets us quickly answer “how long is the arithmetic run that stops right before `i`?”. |
| **Suffix scan** | `suffix[i]` = length of the longest arithmetic sub‑array **starting** at index `i` (without any modification). | Symmetrically, we can answer “how long is the arithmetic run that starts right after `i`?”. |
| **Combine & try to fix one element** | For every position `i` we consider three possibilities: <br>1. Keep the original element – the answer is simply `max(prefix[i], suffix[i])`. <br>2. Delete/replace `nums[i]` and **concatenate** the left and right runs (if the two runs can be merged into a single arithmetic progression). <br>3. Extend either the left run **or** the right run by tweaking `nums[i]` to keep the same common difference. | By enumerating every index as the “potentially changed” element we guarantee that the optimal solution (which changes at most one element) will be examined. The pre‑computed `prefix` and `suffix` arrays give us O(1) access to the lengths of the surrounding runs, so the whole algorithm stays linear. |

### Core ideas in plain language  

1. **Detect existing arithmetic runs** – a single forward pass builds `prefix`. If the current difference equals the previous one, we extend the run; otherwise we restart with length 2 (any two numbers form an arithmetic pair).  
2. **Detect runs in the opposite direction** – a backward pass builds `suffix` using the same rule but looking to the right.  
3. **Merge runs across a single “bad” element** – suppose we want to delete `nums[i]`. The left run ends at `i‑1`, the right run starts at `i+1`. They can be merged only when the three‑step gap `(nums[i+1] - nums[i‑2])` is divisible by 3 and the implied common difference matches both sides.  
4. **Extend a run by fixing the middle element** – if the left run has common difference `d`, we can set `nums[i]` such that `nums[i] - nums[i‑1] = d` **and** `nums[i+1] - nums[i] = d`. This is possible when `nums[i+1] - nums[i‑1] = 2*d`. The symmetric case works for the right side.

All these checks are performed in a single loop over `i`, giving an overall **O(n)** time solution with **O(n)** auxiliary space for the two helper arrays.

---

## 2️⃣ Dry Run  

We will walk through the algorithm with a small, illustrative input:

```
nums = [1, 2, 4, 6, 8, 10]
```

The array is almost arithmetic with common difference 2, except the element `4` (index 2) breaks the pattern.

### Initialisation  

| Variable | Value |
|----------|-------|
| `n` | 6 |
| `prefix` | `[1,1,1,1,1,1]` (filled with 1) |
| `suffix` | `[1,1,1,1,1,1]` (filled with 1) |
| `prefix[1] = 2` | → `prefix = [1,2,1,1,1,1]` |
| `suffix[n‑2] = suffix[4] = 2` | → `suffix = [1,1,1,1,2,1]` |

### 1️⃣ Build `prefix` (forward scan)

```
i = 2:  nums[2]-nums[1] = 4-2 = 2
       nums[1]-nums[0] = 2-1 = 1   → not equal
       prefix[2] = 2
i = 3:  6-4 = 2   vs   4-2 = 2   → equal
       prefix[3] = prefix[2] + 1 = 3
i = 4:  8-6 = 2   vs   6-4 = 2   → equal
       prefix[4] = prefix[3] + 1 = 4
i = 5: 10-8 = 2   vs   8-6 = 2   → equal
       prefix[5] = prefix[4] + 1 = 5
```

Resulting `prefix`:

```
index : 0 1 2 3 4 5
value : 1 2 2 3 4 5
```

Interpretation – the longest arithmetic sub‑array **ending** at each index.

### 2️⃣ Build `suffix` (backward scan)

```
i = 3:  nums[3]-nums[4] = 6-8 = -2
       nums[4]-nums[5] = 8-10 = -2   → equal
       suffix[3] = suffix[4] + 1 = 3
i = 2:  4-6 = -2   vs   6-8 = -2   → equal
       suffix[2] = suffix[3] + 1 = 4
i = 1:  2-4 = -2   vs   4-6 = -2   → equal
       suffix[1] = suffix[2] + 1 = 5
i = 0:  1-2 = -1   vs   2-4 = -2   → not equal
       suffix[0] = 2
```

Resulting `suffix`:

```
index : 0 1 2 3 4 5
value : 2 5 4 3 2 1
```

Interpretation – the longest arithmetic sub‑array **starting** at each index.

### 3️⃣ Scan for the answer  

We maintain `ans = 0`.

#### First pass – plain prefix / suffix values  

```
i = 0: ans = max(0,1,2) = 2
i = 1: ans = max(2,2,5) = 5
i = 2: ans = max(5,2,4) = 5
i = 3: ans = max(5,3,3) = 5
i = 4: ans = max(5,4,2) = 5
i = 5: ans = max(5,5,1) = 5
```

So far `ans = 5` (the longest *unchanged* arithmetic sub‑array is `[2,4,6,8,10]`).

#### Second pass – try to “fix” one element  

We iterate `i = 0 … 5`.  
Only the indices where a merge is possible matter; the crucial one is `i = 2` (the bad `4`).

*For `i = 2`*  

- `left = prefix[1] = 2` (sub‑array `[1,2]`)  
- `right = suffix[3] = 3` (sub‑array `[6,8,10]`)  

**Merge check** (the block with `d % 3 == 0`):  

```
d = nums[i+1] - nums[i-2] = nums[3] - nums[0] = 6 - 1 = 5
5 % 3 != 0  → the three‑step gap cannot be split into three equal parts,
             so we cannot merge the left and right runs into a single arithmetic
             progression by changing only nums[2].
```

**Extend left run** (the block `if (i >= 2 && i < n-1)`)  

```
d = nums[i-1] - nums[i-2] = nums[1] - nums[0] = 2 - 1 = 1
Check: nums[i+1] - nums[i-1] = nums[3] - nums[1] = 6 - 2 = 4
Is 4 == 2*d (2) ? No → cannot extend left run by fixing nums[2].
```

**Extend right run** (the symmetric block)  

```
d = nums[i+2] - nums[i+1] = nums[4] - nums[3] = 8 - 6 = 2
Check: nums[i+1] - nums[i-1] = 6 - 2 = 4
Is 4 == 2*d (4) ? Yes → we can set nums[2] = 4 (already 4) or any value that
makes the difference 2 on both sides.
Resulting length = 1 (the changed element) + right (3) + 1 (the element before i)
                 = left + 1 + 1 = 2 + 1 + 1 = 4   (but we already have 5, so no improvement)
```

All other indices either cannot merge or only produce lengths ≤ 5.  

**Final answer** returned: `5`.

The algorithm correctly reports that the longest arithmetic sub‑array achievable with at most one modification is of length **5** (`[2,4,6,8,10]`).

---

## 3️⃣ Complexity Analysis  

| Metric | Value | Reason |
|--------|-------|--------|
| **Time** | **O(n)** | One forward pass (`prefix`), one backward pass (`suffix`), and a final linear scan that performs only O(1) work per index. |
| **Space** | **O(n)** | Two auxiliary integer arrays `prefix` and `suffix`, each of size `n`. No additional data structures of larger order are used. |

The solution therefore scales linearly with the input size, making it suitable for the typical LeetCode constraints (up to 10⁵ elements).

---

### TL;DR  

* Build `prefix` and `suffix` to know the length of every maximal arithmetic segment that ends/starts at each position.  
* For every index treat it as the *potentially changed* element and evaluate: (a) keep it, (b) delete/replace it and merge left/right runs, (c) extend a run by adjusting the element.  
* Keep the maximum length encountered.  

The approach runs in **O(n)** time, uses **O(n)** extra space, and handles the “change at most one element” requirement elegantly.  

*Keywords*: longest arithmetic subarray, LeetCode solution, Java solution, prefix array, suffix array, time complexity, space complexity, arithmetic progression, linear scan.