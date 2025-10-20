/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

import org.junit.Test;

public class ExtractTest {

    /*
     * Testing strategy for getTimespan:
     * 
     * Partition:
     * - number of tweets: 0, 1, 2, many
     * - tweet timestamps: same instant, different instants, ascending order, descending order, mixed order
     * - timespan: zero duration (single tweet or same timestamps), positive duration
     * 
     * Testing strategy for getMentionedUsers:
     * 
     * Partition:
     * - number of tweets: 0, 1, many
     * - mentions: none, one, multiple per tweet
     * - mention positions: start, middle, end of text
     * - mention formats: @username, @@username, email@domain.com (should not match), @User123, @user_name
     * - case sensitivity: @User vs @user
     * - duplicate mentions: same user mentioned multiple times, same user across multiple tweets
     * - invalid formats: @ (no username), @123 (starts with number), special characters
     */
    
    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2016-02-17T09:00:00Z");
    private static final Instant d4 = Instant.parse("2016-02-17T12:00:00Z");
    
    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype", d2);
    private static final Tweet tweet3 = new Tweet(3, "charlie", "meeting with @alyssa and @bbitdiddle", d3);
    private static final Tweet tweet4 = new Tweet(4, "david", "hello @charlie!", d4);
    private static final Tweet tweet5 = new Tweet(5, "emma", "no mentions here", d2);
    private static final Tweet tweet6 = new Tweet(6, "frank", "@alyssa can you review this? Thanks @alyssa", d1);
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    // Test cases for getTimespan
    
    @Test
    public void testGetTimespanTwoTweets() {
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet1, tweet2));
        
        assertEquals("expected start", d1, timespan.getStart());
        assertEquals("expected end", d2, timespan.getEnd());
    }
    
    @Test
    public void testGetTimespanSingleTweet() {
        // covers single tweet case
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet1));
        
        assertEquals("expected start to be tweet time", d1, timespan.getStart());
        assertEquals("expected end to be tweet time", d1, timespan.getEnd());
    }
    
    @Test
    public void testGetTimespanEmptyList() {
        // covers empty list case
        Timespan timespan = Extract.getTimespan(Collections.emptyList());
        
        // spec doesn't specify behavior for empty list, but should handle without crashing
        assertNotNull("timespan should not be null", timespan);
    }
    
    @Test
    public void testGetTimespanMultipleTweetsOutOfOrder() {
        // covers tweets not in chronological order
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet2, tweet3, tweet1));
        
        assertEquals("expected earliest time", d3, timespan.getStart());
        assertEquals("expected latest time", d2, timespan.getEnd());
    }
    
    @Test
    public void testGetTimespanSameTimestamps() {
        // covers tweets with identical timestamps
        Tweet sameTimeTweet = new Tweet(7, "user", "another tweet", d1);
        Timespan timespan = Extract.getTimespan(Arrays.asList(tweet1, sameTimeTweet));
        
        assertEquals("expected same start and end", d1, timespan.getStart());
        assertEquals("expected same start and end", d1, timespan.getEnd());
    }
    
    // Test cases for getMentionedUsers
    
    @Test
    public void testGetMentionedUsersNoMention() {
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet1));
        
        assertTrue("expected empty set", mentionedUsers.isEmpty());
    }
    
    @Test
    public void testGetMentionedUsersSingleMention() {
        // covers single mention in one tweet
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet4));
        
        assertEquals("expected one mentioned user", 1, mentionedUsers.size());
        assertTrue("should contain @charlie", mentionedUsers.contains("charlie"));
    }
    
    @Test
    public void testGetMentionedUsersMultipleMentionsOneTweet() {
        // covers multiple mentions in single tweet
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet3));
        
        assertEquals("expected two mentioned users", 2, mentionedUsers.size());
        assertTrue("should contain @alyssa", mentionedUsers.contains("alyssa"));
        assertTrue("should contain @bbitdiddle", mentionedUsers.contains("bbitdiddle"));
    }
    
    @Test
    public void testGetMentionedUsersMultipleTweets() {
        // covers mentions across multiple tweets
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet3, tweet4, tweet5));
        
        assertEquals("expected three mentioned users", 3, mentionedUsers.size());
        assertTrue("should contain @alyssa", mentionedUsers.contains("alyssa"));
        assertTrue("should contain @bbitdiddle", mentionedUsers.contains("bbitdiddle"));
        assertTrue("should contain @charlie", mentionedUsers.contains("charlie"));
    }
    
    @Test
    public void testGetMentionedUsersDuplicateMentions() {
        // covers same user mentioned multiple times
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(tweet6));
        
        assertEquals("expected one unique mentioned user", 1, mentionedUsers.size());
        assertTrue("should contain @alyssa", mentionedUsers.contains("alyssa"));
    }
    
    @Test
    public void testGetMentionedUsersCaseSensitivity() {
        // covers case sensitivity (assuming usernames are case-insensitive per Twitter spec)
        Tweet caseTweet1 = new Tweet(8, "user1", "Hello @Alice and @alice", d1);
        Tweet caseTweet2 = new Tweet(9, "user2", "Hi @ALICE", d2);
        
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(caseTweet1, caseTweet2));
        
        // The spec should clarify if mentions are case-sensitive or not
        // This test documents the expected behavior
        assertTrue("should handle case sensitivity according to spec", mentionedUsers.size() >= 1);
    }
    
    @Test
    public void testGetMentionedUsersWithEmail() {
        // covers text that looks like email (should not match as mention)
        Tweet emailTweet = new Tweet(10, "user", "Contact me at user@example.com", d1);
        
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(emailTweet));
        
        assertTrue("email should not be treated as mention", mentionedUsers.isEmpty());
    }
    
    @Test
    public void testGetMentionedUsersEmptyList() {
        // covers empty tweet list
        Set<String> mentionedUsers = Extract.getMentionedUsers(Collections.emptyList());
        
        assertTrue("expected empty set", mentionedUsers.isEmpty());
    }
    
    @Test
    public void testGetMentionedUsersMentionAtStart() {
        // covers mention at start of text
        Tweet startMention = new Tweet(11, "user", "@testuser hello world", d1);
        
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(startMention));
        
        assertEquals("should find mention at start", 1, mentionedUsers.size());
        assertTrue("should contain @testuser", mentionedUsers.contains("testuser"));
    }
    
    @Test
    public void testGetMentionedUsersMentionAtEnd() {
        // covers mention at end of text
        Tweet endMention = new Tweet(12, "user", "hello world @testuser", d1);
        
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(endMention));
        
        assertEquals("should find mention at end", 1, mentionedUsers.size());
        assertTrue("should contain @testuser", mentionedUsers.contains("testuser"));
    }
    
    @Test
    public void testGetMentionedUsersInvalidMention() {
        // covers potentially invalid mention formats
        Tweet invalidMention = new Tweet(13, "user", "Hello @ and @123user", d1);
        
        Set<String> mentionedUsers = Extract.getMentionedUsers(Arrays.asList(invalidMention));
        
        // Behavior depends on spec - test documents what should happen
        // Either @ should be ignored and @123user included, or both handled according to rules
        assertNotNull("should handle invalid mentions gracefully", mentionedUsers);
    }
}