import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for the P2.1 n-gram predictor: TextProcessor, NGramModel,
 * and Predictor.predictNextWord. Uses the milestone-check texts inline.
 */
class PredictorTest {

    static final String A = "The red fox can\u2019t jump. The red fox jumps over 2 logs!\n"
            + "Wait... the fox jumps.";
    static final String B = "\"Who jumps?\" asked the owl. The owl jumps, and the fox runs. The owl sleeps";
    static final String C = "The fox runs. The fox runs. The owl runs.";

    static List<List<String>> all;
    static HashMap<String, List<String>> bi;
    static HashMap<String, List<String>> tri;

    static List<List<String>> sentencesOf(String text) {
        return TextProcessor.tokensToSentances(TextProcessor.tokenize(text));
    }

    @BeforeAll
    static void build() {
        all = new ArrayList<>();
        all.addAll(sentencesOf(A));  
        all.addAll(sentencesOf(B));
        all.addAll(sentencesOf(C));
        NGramModel model = new NGramModel();
        bi = model.biGramMap(all);
        tri = model.triGramMap(all);
    }

    static int count(HashMap<String, List<String>> map, String key, String word) {
        List<String> list = map.get(key);
        return list == null ? 0 : Collections.frequency(list, word);
    }

    static String predict(String input) {
        return Predictor.predictNextWord(input, bi, tri);
    }

    //TextProcessor

    @Test
    void tokenizeLowercasesAndSplitsPunctuation() {
        assertEquals(Arrays.asList("the", "red", "fox", "jumps", "."),
                TextProcessor.tokenize("The Red Fox jumps."));
    }

    @Test
    void tokenizeKeepsContractionsAndNormalizesCurlyApostrophe() {
        assertEquals(Arrays.asList("don't", "can't"),
                TextProcessor.tokenize("don't can\u2019t"));
    }

    @Test
    void tokenizeDropsDigitsCommasAndQuotes() {
        assertEquals(Arrays.asList("who", "jumps", "over", "logs"),
                TextProcessor.tokenize("\"Who jumps,\" over 2 logs"));
    }

    @Test
    void sentencesStartWithMarkerAndSplitAtEnders() {
        List<List<String>> s = sentencesOf("Go! Why? Stop.");
        assertEquals(3, s.size());
        assertEquals(Arrays.asList("<s>", "go", "!"), s.get(0));
        assertEquals(Arrays.asList("<s>", "why", "?"), s.get(1));
        assertEquals(Arrays.asList("<s>", "stop", "."), s.get(2));
    }

    @Test
    void ellipsisIsOneSentenceAndMissingPeriodStillCounts() {
        assertEquals(2, sentencesOf("Wait... the fox jumps.").size());
        assertEquals(Arrays.asList(Arrays.asList("<s>", "the", "owl", "sleeps")),
                sentencesOf("The owl sleeps"));
        assertTrue(sentencesOf("").isEmpty());
    }

    @Test
    void selfCheckHas11SentencesAnd49Tokens() {
        assertEquals(11, all.size());
        int total = 0;
        for (List<String> s : all) total += s.size() - 1;
        assertEquals(49, total);
    }

    //NGramModel

    @Test
    void bigramCountsMatchSelfCheck() {
        assertEquals(8, count(bi, "<s>", "the"));
        assertEquals(4, count(bi, "the", "fox"));
        assertEquals(3, count(bi, "fox", "runs"));
        assertEquals(4, count(bi, "runs", "."));
        assertEquals(1, count(bi, "jumps", "?"));
    }

    @Test
    void trigramCountsMatchSelfCheck() {
        assertEquals(3, count(tri, "<s> the", "fox"));
        assertEquals(3, count(tri, "the fox", "runs"));
        assertEquals(1, count(tri, "the owl", "sleeps"));
        assertEquals(1, count(tri, "red fox", "can't"));
    }

    @Test
    void valuesKeepDuplicates() {
        assertEquals(Arrays.asList(".", ".", ".", "."), bi.get("runs"));
    }

    @Test
    void noNgramsAcrossSentencesOrFiles() {
        assertNull(bi.get("sleeps"));        // end of b.txt, no entry
        assertNull(tri.get("owl sleeps"));
        assertNull(bi.get("."));             
        assertNull(tri.get("jumps ."));
        for (List<String> v : bi.values()) assertFalse(v.contains("<s>"));
        for (List<String> v : tri.values()) assertFalse(v.contains("<s>"));
    }

    //predictNextWord

    @Test
    void trigramMostFrequent() {
        assertEquals("runs", predict("the fox"));
    }

    @Test
    void tiesBreakAlphabetically() {
        assertEquals("can't", predict("the red fox")); // can't vs jumps
        assertEquals(".", predict("the owl"));         // four-way tie
    }

    @Test
    void fallsBackToBigram() {
        assertEquals("runs", predict("zebra fox"));
        assertEquals("fox", predict("red"));
    }

    @Test
    void inputIsLowercasedAndCurlyApostropheWorks() {
        assertEquals("?", predict("Who JUMPS"));
        assertEquals("jump", predict("fox can't"));
    }

    @Test
    void inputEndingInEnderResetsContext() {
        assertEquals("the", predict("the fox jumps."));
        assertEquals("the", predict("who jumps?"));
    }

    @Test
    void emptyInputUsesStartMarker() {
        assertEquals("the", predict(""));
    }

    @Test
    void unknownWordsAndFileBoundaryGiveNoPrediction() {
        assertNull(predict("zebra"));
        assertNull(predict("owl sleeps"));
    }
}