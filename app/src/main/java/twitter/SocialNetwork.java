package twitter;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SocialNetwork {

    /**
     * Infers a social network from a list of tweets.
     * A user follows another user if they mention them in their tweets.
     *
     * @param tweets list of tweets
     * @return a map where each key is a user and each value is a set of users they follow
     */
    public static Map<String, Set<String>> guessFollowsGraph(List<Tweet> tweets) {
    Map<String, Set<String>> followsGraph = new HashMap<>();
    Pattern mentionPattern = Pattern.compile("(?<=@)\\w+", Pattern.CASE_INSENSITIVE);

    for (Tweet tweet : tweets) {
        String author = tweet.getAuthor().toLowerCase();
        Matcher matcher = mentionPattern.matcher(tweet.getText());
        Set<String> mentionedUsers = new HashSet<>();

        while (matcher.find()) {
            String mentionedUser = matcher.group().toLowerCase();
            if (!mentionedUser.equals(author)) {
                mentionedUsers.add(mentionedUser);
            }
        }

        // Only add the author if they mentioned someone
        if (!mentionedUsers.isEmpty()) {
            followsGraph.putIfAbsent(author, new HashSet<>());
            followsGraph.get(author).addAll(mentionedUsers);
        }
    }

    return followsGraph;
}


    /**
     * Returns a list of influencers sorted by their number of followers.
     *
     * @param followsGraph map from user to set of users they follow
     * @return list of users sorted by influence (descending)
     */
    public static List<String> influencers(Map<String, Set<String>> followsGraph) {
    Map<String, Integer> followerCount = new HashMap<>();

    for (Map.Entry<String, Set<String>> entry : followsGraph.entrySet()) {
        for (String followed : entry.getValue()) {
            followerCount.put(followed, followerCount.getOrDefault(followed, 0) + 1);
        }
    }

    List<String> influencers = new ArrayList<>(followerCount.keySet());
    influencers.sort((a, b) -> followerCount.get(b) - followerCount.get(a));

    return influencers;
}

}
