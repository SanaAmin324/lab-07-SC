/* Copyright (c) 2007-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package twitter;

import static org.junit.Assert.*;

import java.time.Instant;
import java.util.*;

import org.junit.Test;

public class SocialNetworkTest {

    /*
     * Testing strategy for guessFollowsGraph():
     * 
     * Partition the input as follows:
     * - no tweets
     * - tweets with no mentions
     * - one tweet with one mention
     * - one tweet with multiple mentions
     * - multiple tweets by the same user
     * - mentions are case-insensitive (e.g. @Bob and @bob should refer to same user)
     * 
     * Testing strategy for influencers():
     * 
     * Partition the input graph as follows:
     * - empty graph
     * - single user with no followers
     * - one influencer (most followed)
     * - multiple influencers
     * - tied influence counts
     */

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    // ---- guessFollowsGraph() TESTS ----
    
    @Test
    public void testGuessFollowsGraphEmpty() {
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(new ArrayList<>());
        assertTrue("expected empty graph", followsGraph.isEmpty());
    }

    @Test
    public void testGuessFollowsGraphNoMentions() {
        Tweet t1 = new Tweet(1, "alice", "Just setting up my twttr", Instant.now());
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(Arrays.asList(t1));
        assertTrue("expected empty graph when no mentions", followsGraph.isEmpty());
    }

    @Test
    public void testGuessFollowsGraphSingleMention() {
        Tweet t1 = new Tweet(1, "alice", "hello @bob", Instant.now());
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(Arrays.asList(t1));

        assertTrue("expected alice to be in graph", followsGraph.containsKey("alice"));
        assertTrue("expected alice to follow bob", followsGraph.get("alice").contains("bob"));
    }

    @Test
    public void testGuessFollowsGraphMultipleMentions() {
        Tweet t1 = new Tweet(1, "alice", "hi @bob and @charlie", Instant.now());
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(Arrays.asList(t1));

        assertEquals("expected two people followed", 2, followsGraph.get("alice").size());
        assertTrue(followsGraph.get("alice").containsAll(Arrays.asList("bob", "charlie")));
    }

    @Test
    public void testGuessFollowsGraphMultipleTweetsSameUser() {
        Tweet t1 = new Tweet(1, "alice", "hi @bob", Instant.now());
        Tweet t2 = new Tweet(2, "alice", "hello again @charlie", Instant.now());
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(Arrays.asList(t1, t2));

        assertEquals("expected alice to follow two users", 2, followsGraph.get("alice").size());
        assertTrue(followsGraph.get("alice").containsAll(Arrays.asList("bob", "charlie")));
    }

    @Test
    public void testGuessFollowsGraphCaseInsensitive() {
        Tweet t1 = new Tweet(1, "alice", "hi @Bob", Instant.now());
        Tweet t2 = new Tweet(2, "ALICE", "hi again @bob", Instant.now());
        Map<String, Set<String>> followsGraph = SocialNetwork.guessFollowsGraph(Arrays.asList(t1, t2));

        assertEquals("expected case-insensitive usernames", 1, followsGraph.keySet().size());
        assertTrue(followsGraph.get("alice").contains("bob"));
    }

    // ---- influencers() TESTS ----
    
    @Test
    public void testInfluencersEmpty() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        assertTrue("expected empty list", influencers.isEmpty());
    }

    @Test
    public void testInfluencersSingleUserNoFollowers() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("alice", new HashSet<>());
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        assertTrue("expected no influencers", influencers.isEmpty());
    }

    @Test
    public void testInfluencersSingleInfluencer() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("alice", new HashSet<>(Arrays.asList("bob")));
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        assertEquals("expected bob to be influencer", "bob", influencers.get(0));
    }

    @Test
    public void testInfluencersMultipleInfluencers() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("alice", new HashSet<>(Arrays.asList("bob", "charlie")));
        followsGraph.put("dave", new HashSet<>(Arrays.asList("bob")));

        List<String> influencers = SocialNetwork.influencers(followsGraph);
        assertEquals("expected bob to be first influencer", "bob", influencers.get(0));
        assertEquals("expected charlie to be second influencer", "charlie", influencers.get(1));
    }

    @Test
    public void testInfluencersTiedInfluence() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        followsGraph.put("alice", new HashSet<>(Arrays.asList("bob")));
        followsGraph.put("dave", new HashSet<>(Arrays.asList("charlie")));

        List<String> influencers = SocialNetwork.influencers(followsGraph);
        assertTrue("expected bob and charlie in any order", influencers.containsAll(Arrays.asList("bob", "charlie")));
    }
}
