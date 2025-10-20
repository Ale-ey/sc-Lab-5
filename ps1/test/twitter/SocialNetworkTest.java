/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

public class SocialNetworkTest {

    /*
     * Testing strategy for guessFollowsGraph():
     * 
     * Partitions:
     * - Input list size: 0, 1, >1
     * - Mentions in tweets: no mentions, single mention, multiple mentions
     * - Authors: single author, multiple authors
     * - Case sensitivity: same username different cases
     * - Self-mentions: author mentions themselves (should be ignored)
     * 
     * Testing strategy for influencers():
     * 
     * Partitions:
     * - Graph size: empty, single user, multiple users
     * - Follower counts: 0 followers, 1 follower, >1 followers
     * - Ties: no ties, some ties, all ties
     * - Order: need to verify descending order by follower count
     */
    
    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2016-02-17T12:00:00Z");
    
    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype", d2);
    private static final Tweet tweet3 = new Tweet(3, "ernie", "Hey @bert, how are you?", d1);
    private static final Tweet tweet4 = new Tweet(4, "alice", "Hello @bob and @charlie!", d2);
    private static final Tweet tweet5 = new Tweet(5, "alice", "Also hi @dave", d3);
    private static final Tweet tweet6 = new Tweet(6, "bob", "Thanks @alice!", d1);
    private static final Tweet tweet7 = new Tweet(7, "charlie", "@alice @bob let's meet up", d2);
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    /*
     * Tests for guessFollowsGraph()
     */
    
    // Test 1: Empty List of Tweets
    @Test
    public void testGuessFollowsGraphEmpty() {
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(new ArrayList<>());
        
        assertTrue("expected empty graph", followsGraph.isEmpty());
    }
    
    // Test 2: Tweets Without Mentions
    @Test
    public void testGuessFollowsGraphNoMentions() {
        List<Tweet> tweets = Arrays.asList(tweet1, tweet2);
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        
        assertTrue("expected empty graph when no mentions", followsGraph.isEmpty());
    }
    
    // Test 3: Single Mention
    @Test
    public void testGuessFollowsGraphSingleMention() {
        List<Tweet> tweets = Arrays.asList(tweet3);
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        
        assertTrue("expected ernie in graph", followsGraph.containsKey("ernie"));
        assertTrue("expected ernie follows bert", followsGraph.get("ernie").contains("bert"));
        assertEquals("expected ernie follows only bert", 1, followsGraph.get("ernie").size());
    }
    
    // Test 4: Multiple Mentions in Single Tweet
    @Test
    public void testGuessFollowsGraphMultipleMentions() {
        List<Tweet> tweets = Arrays.asList(tweet4);
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        
        assertTrue("expected alice in graph", followsGraph.containsKey("alice"));
        assertTrue("expected alice follows bob", followsGraph.get("alice").contains("bob"));
        assertTrue("expected alice follows charlie", followsGraph.get("alice").contains("charlie"));
        assertEquals("expected alice follows 2 people", 2, followsGraph.get("alice").size());
    }
    
    // Test 5: Multiple Tweets from One User
    @Test
    public void testGuessFollowsGraphMultipleTweetsOneUser() {
        List<Tweet> tweets = Arrays.asList(tweet4, tweet5);
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        
        assertTrue("expected alice in graph", followsGraph.containsKey("alice"));
        assertTrue("expected alice follows bob", followsGraph.get("alice").contains("bob"));
        assertTrue("expected alice follows charlie", followsGraph.get("alice").contains("charlie"));
        assertTrue("expected alice follows dave", followsGraph.get("alice").contains("dave"));
        assertEquals("expected alice follows 3 people", 3, followsGraph.get("alice").size());
    }
    
    // Test 6: Case Insensitivity
    @Test
    public void testGuessFollowsGraphCaseInsensitive() {
        Tweet tweetUpperCase = new Tweet(8, "ALICE", "Hello @BOB!", d1);
        List<Tweet> tweets = Arrays.asList(tweetUpperCase);
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        
        // Should work with lowercase keys
        assertTrue("expected alice (lowercase) in graph", 
                   followsGraph.containsKey("alice") || followsGraph.containsKey("ALICE"));
    }
    
    // Test 7: Self-mention should be ignored
    @Test
    public void testGuessFollowsGraphSelfMention() {
        Tweet selfMention = new Tweet(9, "alice", "Check out my profile @alice", d1);
        List<Tweet> tweets = Arrays.asList(selfMention);
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(tweets);
        
        // Alice should not follow herself
        if (followsGraph.containsKey("alice")) {
            assertFalse("alice should not follow herself", followsGraph.get("alice").contains("alice"));
        }
    }
    
    /*
     * Tests for influencers()
     */
    
    // Test 8: Empty Graph
    @Test
    public void testInfluencersEmpty() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        
        assertTrue("expected empty list", influencers.isEmpty());
    }
    
    // Test 9: Single User Without Followers
    @Test
    public void testInfluencersSingleUserNoFollowers() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("alice", new HashSet<>(Arrays.asList("bob")));
        
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        
        assertEquals("expected 2 users in result", 2, influencers.size());
        assertEquals("expected bob first (1 follower)", "bob", influencers.get(0));
        assertEquals("expected alice second (0 followers)", "alice", influencers.get(1));
    }
    
    // Test 10: Single Influencer
    @Test
    public void testInfluencersSingleInfluencer() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("alice", new HashSet<>(Arrays.asList("bob")));
        followsGraph.put("charlie", new HashSet<>(Arrays.asList("bob")));
        
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        
        assertTrue("expected bob to be most influential", influencers.get(0).equals("bob"));
    }
    
    // Test 11: Multiple Influencers in Order
    @Test
    public void testInfluencersMultipleInfluencers() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        // bob has 3 followers (alice, charlie, dave)
        followsGraph.put("alice", new HashSet<>(Arrays.asList("bob")));
        followsGraph.put("charlie", new HashSet<>(Arrays.asList("bob")));
        followsGraph.put("dave", new HashSet<>(Arrays.asList("bob", "charlie")));
        // charlie has 1 follower (dave)
        // alice has 0 followers
        
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        
        assertEquals("expected 4 users", 4, influencers.size());
        assertEquals("expected bob first (3 followers)", "bob", influencers.get(0));
        assertEquals("expected charlie second (1 follower)", "charlie", influencers.get(1));
        // alice and dave both have 0 followers, order doesn't matter between them
        assertTrue("expected alice or dave third", 
                   influencers.get(2).equals("alice") || influencers.get(2).equals("dave"));
        assertTrue("expected alice or dave fourth", 
                   influencers.get(3).equals("alice") || influencers.get(3).equals("dave"));
    }
    
    // Test 12: Tied Influence
    @Test
    public void testInfluencersTiedInfluence() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("alice", new HashSet<>(Arrays.asList("bob")));
        followsGraph.put("charlie", new HashSet<>(Arrays.asList("dave")));
        
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        
        assertEquals("expected 4 users", 4, influencers.size());
        // bob and dave both have 1 follower each
        assertTrue("expected bob or dave first", 
                   influencers.get(0).equals("bob") || influencers.get(0).equals("dave"));
        assertTrue("expected bob or dave second", 
                   influencers.get(1).equals("bob") || influencers.get(1).equals("dave"));
        // alice and charlie both have 0 followers
        assertTrue("expected alice or charlie third", 
                   influencers.get(2).equals("alice") || influencers.get(2).equals("charlie"));
        assertTrue("expected alice or charlie fourth", 
                   influencers.get(3).equals("alice") || influencers.get(3).equals("charlie"));
    }

    /*
     * Warning: all the tests you write here must be runnable against any
     * SocialNetwork class that follows the spec. It will be run against several
     * staff implementations of SocialNetwork, which will be done by overwriting
     * (temporarily) your version of SocialNetwork with the staff's version.
     * DO NOT strengthen the spec of SocialNetwork or its methods.
     * 
     * In particular, your test cases must not call helper methods of your own
     * that you have put in SocialNetwork, because that means you're testing a
     * stronger spec than SocialNetwork says. If you need such helper methods,
     * define them in a different class. If you only need them in this test
     * class, then keep them in this test class.
     */

}
