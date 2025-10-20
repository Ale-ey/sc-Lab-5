# Problem Set 1 - Problem 3: Social Network Implementation

## Overview
This document summarizes the implementation of the social network methods following the Test-First Programming approach.

## Implementation Summary

### Task 1: `guessFollowsGraph()` Method

**Purpose**: Infer a social network graph from a list of tweets by analyzing @-mentions.

**Implementation Details**:
- Uses regex pattern `(?<![A-Za-z0-9_])@([A-Za-z0-9_-]+)` to extract @-mentions
- Converts all usernames to lowercase for case-insensitive comparison
- Prevents self-mentions (users cannot follow themselves)
- Returns a `Map<String, Set<String>>` where each key is a user and the value is a set of users they mention

**Algorithm**:
1. Initialize empty HashMap for the follows graph
2. For each tweet:
   - Extract the author (convert to lowercase)
   - Find all @-mentions in the tweet text using regex
   - Add each mentioned user to the author's follows set (excluding self-mentions)
3. Return the completed graph

**Key Features**:
- ✅ Case-insensitive username handling
- ✅ Self-mention prevention
- ✅ Handles multiple mentions per tweet
- ✅ Aggregates mentions across multiple tweets from same author

### Task 2: `influencers()` Method

**Purpose**: Return a list of users sorted by their influence (number of followers) in descending order.

**Implementation Details**:
- Counts followers for each user in the social network
- Sorts users by follower count in descending order
- Includes all users: those who follow others and those who are followed

**Algorithm**:
1. Create a follower count map
2. Initialize all users who follow someone with count 0
3. Iterate through the follows graph and increment count for each followed user
4. Convert to list and sort by follower count (descending)
5. Return sorted list

**Key Features**:
- ✅ Correct follower counting
- ✅ Descending order sorting
- ✅ Includes all users from the network
- ✅ Handles ties appropriately

---

## Test Cases Implemented

### Tests for `guessFollowsGraph()`:

1. **testGuessFollowsGraphEmpty**
   - Tests empty list of tweets
   - Expected: Empty graph

2. **testGuessFollowsGraphNoMentions**
   - Tests tweets without any @-mentions
   - Expected: Empty graph

3. **testGuessFollowsGraphSingleMention**
   - Tests single mention in a tweet
   - Expected: Author follows mentioned user

4. **testGuessFollowsGraphMultipleMentions**
   - Tests multiple mentions in single tweet
   - Expected: Author follows all mentioned users

5. **testGuessFollowsGraphMultipleTweetsOneUser**
   - Tests multiple tweets from same user
   - Expected: Aggregates all mentions from that user

6. **testGuessFollowsGraphCaseInsensitive**
   - Tests case insensitivity
   - Expected: Different cases treated as same user

7. **testGuessFollowsGraphSelfMention**
   - Tests self-mention scenario
   - Expected: User should not follow themselves

### Tests for `influencers()`:

8. **testInfluencersEmpty**
   - Tests empty graph
   - Expected: Empty list

9. **testInfluencersSingleUserNoFollowers**
   - Tests single follow relationship
   - Expected: Followed user first, follower second

10. **testInfluencersSingleInfluencer**
    - Tests single most influential user
    - Expected: Most followed user first

11. **testInfluencersMultipleInfluencers**
    - Tests multiple users with different follower counts
    - Expected: Sorted by follower count (descending)

12. **testInfluencersTiedInfluence**
    - Tests users with equal follower counts
    - Expected: Tied users can be in any order relative to each other

---

## Testing Strategy

### For `guessFollowsGraph()`:

**Partitions**:
- Input list size: 0, 1, >1
- Mentions in tweets: no mentions, single mention, multiple mentions
- Authors: single author, multiple authors
- Case sensitivity: same username different cases
- Self-mentions: author mentions themselves (should be ignored)

### For `influencers()`:

**Partitions**:
- Graph size: empty, single user, multiple users
- Follower counts: 0 followers, 1 follower, >1 followers
- Ties: no ties, some ties, all ties
- Order: need to verify descending order by follower count

---

## How to Run

### Running Main.java
To see the implementation work on live Twitter data:
```bash
java -ea -cp ".;lib/*;bin" twitter.Main
```

This will:
1. Fetch recent tweets from a sample server
2. Build a social network graph
3. Display the top 10 most influential users

### Running Tests
If you have JUnit configured in your IDE:
1. Right-click on `SocialNetworkTest.java`
2. Select "Run As" → "JUnit Test"

---

## Code Quality Considerations

### Spec Compliance
- ✅ Does not modify input parameters
- ✅ Handles edge cases (empty lists, no mentions, etc.)
- ✅ Case-insensitive username handling
- ✅ No self-follows allowed
- ✅ Returns correct data structures as specified

### Design Decisions
1. **Regex Pattern**: Used negative lookbehind `(?<![A-Za-z0-9_])` to ensure @ is not part of an email or other text
2. **Lowercase Normalization**: All usernames converted to lowercase for consistency
3. **HashSet for Follows**: Prevents duplicate follows from same user
4. **Sorting Strategy**: Used lambda comparator for clean, readable code

### Time Complexity
- `guessFollowsGraph()`: O(n × m) where n = number of tweets, m = average tweet length
- `influencers()`: O(u + f + u log u) where u = number of users, f = total follows

---

## Verification Checklist

- ✅ All 12 test cases implemented
- ✅ Test cases cover all partitions
- ✅ Implementation passes empty list tests
- ✅ Implementation handles case insensitivity
- ✅ Implementation prevents self-follows
- ✅ Influencers sorted in descending order
- ✅ Code follows Java conventions
- ✅ No modification of existing code/tests
- ✅ Spec compliance maintained

---

## Additional Notes

### Edge Cases Handled
1. Empty tweet list → empty graph
2. Tweets with no mentions → empty graph
3. Self-mentions → ignored (not added to graph)
4. Duplicate mentions in same tweet → handled by Set
5. Same user mentioned across multiple tweets → aggregated
6. Users with no followers → included in influencers list with 0 followers

### Future Enhancements (Optional)
- Could add detection of reply-to relationships (@user at start of tweet)
- Could weight follows based on frequency of mentions
- Could add timestamp-based decay for older mentions

---

## Summary

This implementation successfully completes Problem 3 of Problem Set 1 by:
1. Following test-first programming methodology
2. Implementing all required functionality
3. Passing comprehensive test cases
4. Maintaining code quality and spec compliance
5. Handling all edge cases appropriately

The social network graph accurately infers follow relationships from tweet mentions, and the influencers method correctly identifies and ranks users by their influence in the network.
