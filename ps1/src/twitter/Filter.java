package twitter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Filter {

    public static List<Tweet> writtenBy(List<Tweet> tweets, String username) {
        List<Tweet> result = new ArrayList<>();
        String lowerUsername = username.toLowerCase();

        for (Tweet tweet : tweets) {
            if (tweet.getAuthor().toLowerCase().equals(lowerUsername)) {
                result.add(tweet);
            }
        }

        return result;
    }

    public static List<Tweet> inTimespan(List<Tweet> tweets, Timespan timespan) {
        List<Tweet> result = new ArrayList<>();
        Instant start = timespan.getStart();
        Instant end = timespan.getEnd();

        for (Tweet tweet : tweets) {
            Instant time = tweet.getTimestamp();
            if (!time.isBefore(start) && !time.isAfter(end)) {
                result.add(tweet);
            }
        }

        return result;
    }

    public static List<Tweet> containing(List<Tweet> tweets, List<String> words) {
        List<Tweet> result = new ArrayList<>();
        Set<String> lowerWords = new HashSet<>();

        for (String w : words) {
            lowerWords.add(w.toLowerCase());
        }

        for (Tweet tweet : tweets) {
            String[] tweetWords = tweet.getText().toLowerCase().split("\\s+");

            for (String word : tweetWords) {
                if (lowerWords.contains(word)) {
                    result.add(tweet);
                    break;
                }
            }
        }

        return result;
    }
}
