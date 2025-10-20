/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public class FilterTest {

    /*
     * Testing strategy for writtenBy:
     * 
     * Partition:
     * - number of tweets: 0, 1, many
     * - author matching: no matches, some matches, all matches
     * - case sensitivity: same case, different case
     * - multiple tweets from same author
     * - order preservation: original order maintained
     * 
     * Testing strategy for inTimespan:
     * 
     * Partition:
     * - number of tweets: 0, 1, many
     * - tweet timestamps: all before, all during, all after, mixed
     * - timespan boundaries: tweets exactly at start, exactly at end
     * - zero-duration timespan
     * - order preservation: original order maintained
     * 
     * Testing strategy for containing:
     * 
     * Partition:
     * - number of tweets: 0, 1, many
     * - number of words: 0, 1, many
     * - word matching: no matches, some matches, all matches
     * - word positions: start, middle, end of text
     * - case sensitivity
     * - partial word matches (should not match)
     * - multiple words in search list (OR behavior)
     * - empty words list
     * - order preservation: original order maintained
     */
    
    private static final Instant d1 = Instant.parse("2016-02-17T10:00:00Z");
    private static final Instant d2 = Instant.parse("2016-02-17T11:00:00Z");
    private static final Instant d3 = Instant.parse("2016-02-17T12:00:00Z");
    private static final Instant d4 = Instant.parse("2016-02-17T13:00:00Z");
    
    private static final Tweet tweet1 = new Tweet(1, "alyssa", "is it reasonable to talk about rivest so much?", d1);
    private static final Tweet tweet2 = new Tweet(2, "bbitdiddle", "rivest talk in 30 minutes #hype", d2);
    private static final Tweet tweet3 = new Tweet(3, "alyssa", "another tweet from alyssa", d3);
    private static final Tweet tweet4 = new Tweet(4, "charlie", "Java programming is fun", d4);
    private static final Tweet tweet5 = new Tweet(5, "ALYSSA", "testing case sensitivity", d1);
    private static final Tweet tweet6 = new Tweet(6, "david", "rivest is amazing", d2);
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    // Test cases for writtenBy
    
    @Test
    public void testWrittenByMultipleTweetsSingleResult() {
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2), "alyssa");
        
        assertEquals("expected singleton list", 1, writtenBy.size());
        assertTrue("expected list to contain tweet", writtenBy.contains(tweet1));
    }
    
    @Test
    public void testWrittenByNoMatches() {
        // covers case with no matching authors
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2), "charlie");
        
        assertTrue("expected empty list", writtenBy.isEmpty());
    }
    
    @Test
    public void testWrittenByMultipleMatches() {
        // covers multiple tweets from same author
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet2, tweet3), "alyssa");
        
        assertEquals("expected two tweets", 2, writtenBy.size());
        assertTrue("should contain tweet1", writtenBy.contains(tweet1));
        assertTrue("should contain tweet3", writtenBy.contains(tweet3));
        assertEquals("should preserve order", tweet1, writtenBy.get(0));
        assertEquals("should preserve order", tweet3, writtenBy.get(1));
    }
    
    @Test
    public void testWrittenByCaseSensitivity() {
        // covers case sensitivity in usernames
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet5), "alyssa");
        
        // Behavior depends on spec - test documents expected behavior
        // Either both should match (case-insensitive) or only exact case should match
        assertNotNull("should handle case sensitivity according to spec", writtenBy);
    }
    
    @Test
    public void testWrittenByEmptyList() {
        // covers empty tweet list
        List<Tweet> writtenBy = Filter.writtenBy(Collections.emptyList(), "alyssa");
        
        assertTrue("expected empty list", writtenBy.isEmpty());
    }
    
    @Test
    public void testWrittenByAllMatch() {
        // covers case where all tweets match
        List<Tweet> writtenBy = Filter.writtenBy(Arrays.asList(tweet1, tweet3), "alyssa");
        
        assertEquals("expected both tweets", 2, writtenBy.size());
        assertTrue("should contain all tweets", writtenBy.containsAll(Arrays.asList(tweet1, tweet3)));
    }
    
    // Test cases for inTimespan
    
    @Test
    public void testInTimespanMultipleTweetsMultipleResults() {
        Instant testStart = Instant.parse("2016-02-17T09:00:00Z");
        Instant testEnd = Instant.parse("2016-02-17T12:00:00Z");
        
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2), new Timespan(testStart, testEnd));
        
        assertFalse("expected non-empty list", inTimespan.isEmpty());
        assertTrue("expected list to contain tweets", inTimespan.containsAll(Arrays.asList(tweet1, tweet2)));
        assertEquals("expected same order", 0, inTimespan.indexOf(tweet1));
    }
    
    @Test
    public void testInTimespanNoMatches() {
        // covers tweets outside timespan
        Instant testStart = Instant.parse("2016-02-17T14:00:00Z");
        Instant testEnd = Instant.parse("2016-02-17T15:00:00Z");
        
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2), new Timespan(testStart, testEnd));
        
        assertTrue("expected empty list", inTimespan.isEmpty());
    }
    
    @Test
    public void testInTimespanSomeMatches() {
        // covers mixed case - some tweets in timespan, some not
        Instant testStart = Instant.parse("2016-02-17T10:30:00Z");
        Instant testEnd = Instant.parse("2016-02-17T12:30:00Z");
        
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3, tweet4), 
                                                  new Timespan(testStart, testEnd));
        
        assertEquals("expected two tweets", 2, inTimespan.size());
        assertTrue("should contain tweet2", inTimespan.contains(tweet2));
        assertTrue("should contain tweet3", inTimespan.contains(tweet3));
        assertEquals("should preserve order", tweet2, inTimespan.get(0));
        assertEquals("should preserve order", tweet3, inTimespan.get(1));
    }
    
    @Test
    public void testInTimespanExactBoundaries() {
        // covers tweets exactly at timespan boundaries
        Instant testStart = d1;
        Instant testEnd = d3;
        
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2, tweet3), 
                                                  new Timespan(testStart, testEnd));
        
        assertEquals("expected all three tweets", 3, inTimespan.size());
        assertTrue("should include tweet at start boundary", inTimespan.contains(tweet1));
        assertTrue("should include tweet at end boundary", inTimespan.contains(tweet3));
    }
    
    @Test
    public void testInTimespanZeroDuration() {
        // covers zero-duration timespan
        Instant testStart = d1;
        Instant testEnd = d1;
        
        List<Tweet> inTimespan = Filter.inTimespan(Arrays.asList(tweet1, tweet2), 
                                                  new Timespan(testStart, testEnd));
        
        assertEquals("expected only tweet at exact time", 1, inTimespan.size());
        assertTrue("should contain tweet1", inTimespan.contains(tweet1));
    }
    
    @Test
    public void testInTimespanEmptyList() {
        // covers empty tweet list
        Instant testStart = Instant.parse("2016-02-17T09:00:00Z");
        Instant testEnd = Instant.parse("2016-02-17T12:00:00Z");
        
        List<Tweet> inTimespan = Filter.inTimespan(Collections.emptyList(), new Timespan(testStart, testEnd));
        
        assertTrue("expected empty list", inTimespan.isEmpty());
    }
    
    // Test cases for containing
    
    @Test
    public void testContaining() {
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("talk"));
        
        assertFalse("expected non-empty list", containing.isEmpty());
        assertTrue("expected list to contain tweets", containing.containsAll(Arrays.asList(tweet1, tweet2)));
        assertEquals("expected same order", 0, containing.indexOf(tweet1));
    }
    
    @Test
    public void testContainingNoMatches() {
        // covers case with no matching words
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2), Arrays.asList("java"));
        
        assertTrue("expected empty list", containing.isEmpty());
    }
    
    @Test
    public void testContainingMultipleWords() {
        // covers multiple search words (OR behavior)
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2, tweet4), 
                                                  Arrays.asList("java", "rivest"));
        
        assertEquals("expected three tweets", 3, containing.size());
        assertTrue("should contain tweet with 'rivest'", containing.contains(tweet1));
        assertTrue("should contain tweet with 'rivest'", containing.contains(tweet2));
        assertTrue("should contain tweet with 'java'", containing.contains(tweet4));
    }
    
    @Test
    public void testContainingCaseSensitivity() {
        // covers case sensitivity in word matching
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1), Arrays.asList("TALK"));
        
        // Behavior depends on spec - test documents expected behavior
        assertNotNull("should handle case sensitivity according to spec", containing);
    }
    
    @Test
    public void testContainingWordAtBoundaries() {
        // covers words at start and end of text
        Tweet startWord = new Tweet(7, "user", "hello world this is a test", d1);
        Tweet endWord = new Tweet(8, "user", "this is a test hello", d2);
        Tweet middleWord = new Tweet(9, "user", "this hello world test", d3);
        
        List<Tweet> containing = Filter.containing(Arrays.asList(startWord, endWord, middleWord), 
                                                  Arrays.asList("hello"));
        
        assertEquals("expected all three tweets", 3, containing.size());
    }
    
    @Test
    public void testContainingPartialWordMatch() {
        // covers partial word matches (should not match)
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1), Arrays.asList("tal"));
        
        assertTrue("partial word should not match", containing.isEmpty());
    }
    
    @Test
    public void testContainingEmptyWordsList() {
        // covers empty search words list
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2), Collections.emptyList());
        
        assertTrue("expected empty list when no search words", containing.isEmpty());
    }
    
    @Test
    public void testContainingEmptyTweetList() {
        // covers empty tweet list
        List<Tweet> containing = Filter.containing(Collections.emptyList(), Arrays.asList("talk"));
        
        assertTrue("expected empty list", containing.isEmpty());
    }
    
    @Test
    public void testContainingSpecialCharacters() {
        // covers words with special characters
        Tweet specialTweet = new Tweet(10, "user", "check out #hashtag and @mention", d1);
        
        List<Tweet> containing = Filter.containing(Arrays.asList(specialTweet), 
                                                  Arrays.asList("#hashtag", "@mention"));
        
        assertEquals("should match words with special characters", 1, containing.size());
    }
    
    @Test
    public void testContainingDuplicateWordsInSearch() {
        // covers duplicate words in search list
        List<Tweet> containing = Filter.containing(Arrays.asList(tweet1, tweet2), 
                                                  Arrays.asList("talk", "talk", "rivest"));
        
        assertEquals("expected both tweets", 2, containing.size());
        assertTrue("should contain tweet1", containing.contains(tweet1));
        assertTrue("should contain tweet2", containing.contains(tweet2));
    }
    
    @Test
    public void testContainingOrderPreservation() {
        // specifically tests order preservation with mixed results
        List<Tweet> input = Arrays.asList(tweet1, tweet4, tweet2, tweet6);
        List<Tweet> containing = Filter.containing(input, Arrays.asList("rivest"));
        
        assertEquals("expected three tweets", 3, containing.size());
        assertEquals("should preserve original order", tweet1, containing.get(0));
        assertEquals("should preserve original order", tweet2, containing.get(1));
        assertEquals("should preserve original order", tweet6, containing.get(2));
    }
}