import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;




/**
 * Probability Calculator class holds the probability and mostFrequent methods that return to the main predictor program the three mosly likely next words 
 * and most frequent words respectively.
 */
public class ProbabilityCalculator{
	/**
	 * probability takes in a list of strings and what data type was used to get the data,
	 * then loops though and finds the three most likely next words printing them to the user with the probability that there correct.
	 * Words with the same count are ranked alphabetically, matching mostFrequent.
	 * 
	 * @param words the ArrayList of words we look though to find the most frequent
	 * @param dataType the type of N-Gram we used
	 */
	public void probability(List<String> words, String dataType) {
	    Map<String, Integer> counts = new HashMap<>();
	    for (String w : words) {
	        if (counts.containsKey(w)) {
	            counts.put(w, counts.get(w) + 1);
	        } else {
	            counts.put(w, 1);
	        }
	    }

	    int total = words.size();

	    for (int rank = 1; rank <= 3; rank++) {
	        if (counts.isEmpty()) {
	            break; 
	        }

	        String bestWord = null;
	        int bestCount = 0;

	        for (String word : counts.keySet()) {
	            int count = counts.get(word);
	            if (count > bestCount || (count == bestCount && word.compareTo(bestWord) < 0)) {
	                bestWord = word;
	                bestCount = count;
	            }
	        }

	        double percent = 100.0 * bestCount / total;
			System.out.printf("%d. %s (%.1f%%) {%s}%n", rank, bestWord, percent, dataType);
	        counts.remove(bestWord);
	    }
	}

	/**
	 * mostFrequent takes in the words from the predictNext word function and loops through them to map the most common words
	 * then loops though and returns the most common.
	 * 
	 * @param words the ArrayList of words we look though to find the most frequent
	 * @return the most common word
	 */
	public String mostFrequent(List<String> words) {
		Map<String, Integer> counts = new HashMap<>();
		for(String w: words){
			counts.put(w, counts.getOrDefault(w, 0) + 1);
		}

	    String best = null;
	    int bestCount = 0;
	    for (Map.Entry<String, Integer> e : counts.entrySet()) {
	        if (e.getValue() > bestCount || (e.getValue() == bestCount && e.getKey().compareTo(best) < 0)) {
	            best = e.getKey();
	            bestCount = e.getValue();
	        }
	    }
	    return best;
	}
}