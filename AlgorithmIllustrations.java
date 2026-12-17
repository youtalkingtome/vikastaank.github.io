import java.util.*;

/**
 * Reviewed Java examples adapted from Vikas Taank's 2024 illustrated algorithm series.
 * Run with Java 17 or later: java AlgorithmIllustrations.java
 */
public class AlgorithmIllustrations {
    // BEGIN maximum
    public static int maximum(int[] a) {
        if (a.length == 0) throw new IllegalArgumentException("Empty array");
        int max = a[0];
        for (int value : a) max = Math.max(max, value);
        return max;
    }
    // END maximum

    // BEGIN palindrome
    public static boolean isPalindrome(int x) {
        if (x < 0) return false;
        int original = x;
        long reversed = 0;
        while (x != 0) {
            reversed = reversed * 10 + x % 10;
            x /= 10;
        }
        return reversed == original;
    }
    // END palindrome

    // BEGIN roman
    // Assumes a valid, canonical Roman numeral.
    public static int romanToInt(String s) {
        int result = 0, previous = 0;
        for (int i = s.length() - 1; i >= 0; i--) {
            int current = switch (s.charAt(i)) {
                case 'I' -> 1;
                case 'V' -> 5;
                case 'X' -> 10;
                case 'L' -> 50;
                case 'C' -> 100;
                case 'D' -> 500;
                case 'M' -> 1000;
                default -> throw new IllegalArgumentException("Invalid symbol");
            };
            result += current < previous ? -current : current;
            previous = current;
        }
        return result;
    }
    // END roman

    // BEGIN stock
    // At most one transaction; nonnegative prices.
    public static int maxProfit(int[] prices) {
        if (prices.length == 0) return 0;
        int min = prices[0], best = 0;
        for (int price : prices) {
            best = Math.max(best, price - min);
            min = Math.min(min, price);
        }
        return best;
    }
    // END stock

    // BEGIN prefix
    // Assumes all strings are non-null.
    public static String commonPrefix(String[] words) {
        if (words.length == 0) return "";
        String first = words[0];
        for (int i = 0; i < first.length(); i++) {
            for (int j = 1; j < words.length; j++) {
                if (i >= words[j].length() || words[j].charAt(i) != first.charAt(i))
                    return first.substring(0, i);
            }
        }
        return first;
    }

    // Candidate-shrinking approach depicted in the original sketch.
    public static String commonPrefixShrink(String[] words) {
        if (words.length == 0) return "";
        String prefix = words[0];
        for (int i = 1; i < words.length; i++) {
            while (!words[i].startsWith(prefix))
                prefix = prefix.substring(0, prefix.length() - 1);
        }
        return prefix;
    }
    // END prefix

    // BEGIN anagram
    // Case-insensitive, ignoring regex whitespace; counts Java char units.
    public static boolean anagram(String a, String b) {
        a = a.replaceAll("\\s+", "").toLowerCase(Locale.ROOT);
        b = b.replaceAll("\\s+", "").toLowerCase(Locale.ROOT);
        if (a.length() != b.length()) return false;
        Map<Character, Integer> count = new HashMap<>();
        for (char c : a.toCharArray()) count.merge(c, 1, Integer::sum);
        for (char c : b.toCharArray()) {
            int remaining = count.getOrDefault(c, 0);
            if (remaining == 0) return false;
            count.put(c, remaining - 1);
        }
        return true;
    }

    // Fixed alphabet variant: input must contain only lowercase a-z.
    public static boolean anagramAZ(String a, String b) {
        if (a.length() != b.length()) return false;
        int[] count = new int[26];
        for (int i = 0; i < a.length(); i++) {
            char x = a.charAt(i), y = b.charAt(i);
            if (x < 'a' || x > 'z' || y < 'a' || y > 'z')
                throw new IllegalArgumentException("Expected lowercase a-z");
            count[x - 'a']++;
            count[y - 'a']--;
        }
        for (int c : count) if (c != 0) return false;
        return true;
    }
    // END anagram

    // BEGIN parentheses
    public static boolean validParentheses(String s) {
        Deque<Character> stack = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            switch (c) {
                case '(', '[', '{' -> stack.push(c);
                case ')', ']', '}' -> {
                    if (stack.isEmpty()) return false;
                    char expected = switch (c) {
                        case ')' -> '(';
                        case ']' -> '[';
                        default -> '{';
                    };
                    if (stack.pop() != expected) return false;
                }
                default -> { return false; }
            }
        }
        return stack.isEmpty();
    }
    // END parentheses

    // BEGIN fixed
    public static long maxWindowSum(int[] a, int k) {
        if (k < 1 || k > a.length) throw new IllegalArgumentException("Invalid k");
        long window = 0, best = Long.MIN_VALUE;
        for (int right = 0; right < a.length; right++) {
            window += a[right];
            if (right >= k - 1) {
                best = Math.max(best, window);
                window -= a[right - k + 1];
            }
        }
        return best;
    }
    // END fixed

    // BEGIN unique
    // Java char units; use code points for full Unicode character semantics.
    public static int longestUniqueSubstring(String s) {
        Map<Character, Integer> last = new HashMap<>();
        int left = 0, best = 0;
        for (int right = 0; right < s.length(); right++) {
            char c = s.charAt(right);
            left = Math.max(left, last.getOrDefault(c, -1) + 1);
            last.put(c, right);
            best = Math.max(best, right - left + 1);
        }
        return best;
    }
    // END unique

    // BEGIN dedup
    // Precondition: the array is sorted in nondecreasing order.
    public static int deduplicateSorted(int[] a) {
        if (a.length == 0) return 0;
        int write = 1;
        for (int read = 1; read < a.length; read++) {
            if (a[read] != a[write - 1]) a[write++] = a[read];
        }
        return write;
    }

    // For unsorted arrays, preserve encounter order with a set.
    public static int[] deduplicateUnsorted(int[] a) {
        Set<Integer> seen = new LinkedHashSet<>();
        for (int value : a) seen.add(value);
        return seen.stream().mapToInt(Integer::intValue).toArray();
    }
    // END dedup

    // BEGIN container
    // Nonnegative heights. A long avoids overflow in width * height.
    public static long maxAreaBruteForce(int[] h) {
        long best = 0;
        for (int i = 0; i < h.length; i++) {
            for (int j = i + 1; j < h.length; j++)
                best = Math.max(best, (long) (j - i) * Math.min(h[i], h[j]));
        }
        return best;
    }

    public static long maxArea(int[] h) {
        int left = 0, right = h.length - 1;
        long best = 0;
        while (left < right) {
            long area = (long) (right - left) * Math.min(h[left], h[right]);
            best = Math.max(best, area);
            if (h[left] < h[right]) left++;
            else right--;
        }
        return best;
    }
    // END container

    // BEGIN linked
    static class MyLinkedList {
        static class Node {
            int data;
            Node next;
            Node(int data) { this.data = data; }
        }

        private Node head;

        public void addNode(int data) {
            Node node = new Node(data);
            if (head == null) {
                head = node;
                return;
            }
            Node current = head;
            while (current.next != null) current = current.next;
            current.next = node;
        }

        public boolean deleteNode(int data) {
            Node current = head, previous = null;
            while (current != null && current.data != data) {
                previous = current;
                current = current.next;
            }
            if (current == null) return false;
            if (previous == null) head = head.next;
            else previous.next = current.next;
            return true;
        }

        public List<Integer> values() {
            List<Integer> result = new ArrayList<>();
            for (Node current = head; current != null; current = current.next)
                result.add(current.data);
            return result;
        }
    }
    // END linked

    private static int tests = 0;
    private static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        tests++;
    }

    public static void main(String[] args) {
        check(maximum(new int[]{1,23,4,4,5,6,29}) == 29, "maximum");
        check(maximum(new int[]{-5,-2,-7}) == -2, "negative maximum");
        check(isPalindrome(121) && isPalindrome(0), "palindrome");
        check(!isPalindrome(-121) && !isPalindrome(10) && !isPalindrome(2147483647), "not palindrome");
        check(romanToInt("IV") == 4 && romanToInt("VI") == 6 && romanToInt("MCMXCIV") == 1994, "Roman");
        check(maxProfit(new int[]{7,1,5,3,6,4}) == 5, "profit");
        check(maxProfit(new int[]{7,5,1}) == 0, "declining prices");
        String[] words = {"flower","flow","flight"};
        check(commonPrefix(words).equals("fl") && commonPrefixShrink(words).equals("fl"), "prefix");
        check(commonPrefix(new String[]{"dog","racecar","car"}).isEmpty(), "no prefix");
        check(commonPrefix(new String[]{}).isEmpty() && commonPrefixShrink(new String[]{"","abc"}).isEmpty(), "empty prefix");
        check(anagram("Listen", "silent") && anagramAZ("listen","silent"), "anagram");
        check(!anagram("aab","abb") && !anagramAZ("aab","abb"), "non-anagram");
        check(validParentheses("()[]{}") && validParentheses("{[]}") && validParentheses(""), "balanced");
        check(!validParentheses("([)]") && !validParentheses("(]") && !validParentheses("(a") && !validParentheses("("), "unbalanced");
        check(maxWindowSum(new int[]{2,1,5,1,3,2}, 3) == 9, "fixed window");
        check(maxWindowSum(new int[]{-5,-2,-7}, 2) == -7, "negative window");
        check(longestUniqueSubstring("abcabcbba") == 3 && longestUniqueSubstring("abba") == 2, "unique");
        check(longestUniqueSubstring("") == 0, "empty unique");
        int[] sorted = {1,1,2,3,3,4};
        int len = deduplicateSorted(sorted);
        check(len == 4 && Arrays.equals(Arrays.copyOf(sorted, len), new int[]{1,2,3,4}), "sorted dedup");
        check(Arrays.equals(deduplicateUnsorted(new int[]{1,4,3,2,1,3}), new int[]{1,4,3,2}), "unsorted dedup");
        check(deduplicateSorted(new int[]{}) == 0, "empty dedup");
        int[] heights = {1,8,6,2,5,4,8,3,7};
        check(maxArea(heights) == 49 && maxAreaBruteForce(heights) == 49, "container");
        check(maxArea(new int[]{}) == 0 && maxArea(new int[]{5}) == 0, "short container");
        Random random = new Random(42);
        for (int trial = 0; trial < 100; trial++) {
            int[] sample = random.ints(2 + random.nextInt(20), 0, 100).toArray();
            check(maxArea(sample) == maxAreaBruteForce(sample), "container comparison " + trial);
        }
        MyLinkedList list = new MyLinkedList();
        check(!list.deleteNode(99), "empty list deletion");
        for (int n : new int[]{10,20,30,40}) list.addNode(n);
        check(list.values().equals(List.of(10,20,30,40)), "list append");
        check(list.deleteNode(30) && list.values().equals(List.of(10,20,40)), "interior delete");
        check(list.deleteNode(10) && list.values().equals(List.of(20,40)), "head delete");
        check(!list.deleteNode(99) && list.deleteNode(40) && list.deleteNode(20) && list.values().isEmpty(), "missing and tail delete");
        System.out.println("Passed " + tests + " checks.");
    }
}
