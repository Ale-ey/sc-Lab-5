/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SocialNetwork provides methods that operate on a social network.
 * 
 * A social network is represented by a Map<String, Set<String>> where map[A] is
 * the set of people that person A follows on Twitter, and all people are
 * represented by their Twitter usernames. Users can't follow themselves. If A
 * doesn't follow anybody, then map[A] may be the empty set, or A may not even exist
 * as a key in the map; this is true even if A is followed by other people in the network.
 * Twitter usernames are not case sensitive, so "ernie" is the same as "ERNie".
 * A username should appear at most once as a key in the map or in any given
 * map[A] set.
 * 
 * DO NOT change the method signatures and specifications of these methods, but
 * you should implement their method bodies, and you may add new public or
 * private methods or classes if you like.
 */
public class SocialNetwork {

    /**
     * Guess who might follow whom, from evidence found in tweets.
     * 
     * @param tweets
     *            a list of tweets providing the evidence, not modified by this
     *            method.
     * @return a social network (as defined above) in which Ernie follows Bert
     *         if and only if there is evidence for it in the given list of
     *         tweets.
     *         One kind of evidence that Ernie follows Bert is if Ernie
     *         @-mentions Bert in a tweet. This must be implemented. Other kinds
     *         of evidence may be used at the implementor's discretion.
     *         All the Twitter usernames in the returned social network must be
     *         either authors or @-mentions in the list of tweets.
     */
    public static Map<String, Set<String>> guessFollowsGraph(List<Tweet> tweets) {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        
        // Pattern to match @-mentions
        // Matches @ followed by username (letters, digits, underscore, hyphen)
        // Uses negative lookbehind to ensure @ is not preceded by alphanumeric or underscore
        Pattern mentionPattern = Pattern.compile("(?<![A-Za-z0-9_])@([A-Za-z0-9_-]+)");
        
        for (Tweet tweet : tweets) {
            String author = tweet.getAuthor().toLowerCase();
            String text = tweet.getText();
            
            // Find all mentions in the tweet
            Matcher matcher = mentionPattern.matcher(text);
            Set<String> mentionedUsers = new HashSet<>();
            
            while (matcher.find()) {
                String mentionedUser = matcher.group(1).toLowerCase();
                
                // Don't add self-mentions (users can't follow themselves)
                if (!mentionedUser.equals(author)) {
                    mentionedUsers.add(mentionedUser);
                }
            }
            
            // If there are any valid mentions, add them to the graph
            if (!mentionedUsers.isEmpty()) {
                // Get existing follows set or create new one
                Set<String> follows = followsGraph.getOrDefault(author, new HashSet<>());
                follows.addAll(mentionedUsers);
                followsGraph.put(author, follows);
            }
        }
        
        return followsGraph;
    }

    /**
     * Find the people in a social network who have the greatest influence, in
     * the sense that they have the most followers.
     * 
     * @param followsGraph
     *            a social network (as defined above)
     * @return a list of all distinct Twitter usernames in followsGraph, in
     *         descending order of follower count.
     */
    public static List<String> influencers(Map<String, Set<String>> followsGraph) {
        // Count followers for each user
        Map<String, Integer> followerCount = new HashMap<>();
        
        // Initialize all users who are doing the following (keys in the graph)
        for (String user : followsGraph.keySet()) {
            followerCount.putIfAbsent(user, 0);
        }
        
        // Count followers for each mentioned user
        for (Map.Entry<String, Set<String>> entry : followsGraph.entrySet()) {
            for (String followedUser : entry.getValue()) {
                followerCount.put(followedUser, followerCount.getOrDefault(followedUser, 0) + 1);
            }
        }
        
        // Convert to list and sort by follower count (descending)
        List<String> influencerList = new ArrayList<>(followerCount.keySet());
        
        // Sort in descending order of follower count
        influencerList.sort((user1, user2) -> {
            int count1 = followerCount.get(user1);
            int count2 = followerCount.get(user2);
            return Integer.compare(count2, count1); // Descending order
        });
        
        return influencerList;
    }

}
