import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;


/**
 * NGramModel is a class that holds the biGram and TriGram Maps code 
 * where when these are called they return maps of the tokens that were entered in
 */
public class NGramModel{
	/**
	 * biGramMap uses the list of lists to loop though and map one word as the key and the next word as the value.
	 * Functionally making it so that when a word comes up we can see some likley responces.
	 * 
	 * @param sentances where the sentences are tokens to be added to the map.
	 * @return build out HashMap of the biGram.
	 */
	public HashMap<String, List<String>> biGramMap(List<List<String>> sentances){
		HashMap<String, List<String>> biGram = new HashMap<>();

		for (List<String> s : sentances){
			for (int i = 0; i < s.size() - 1; i++) {
				String key = s.get(i);
				if(!biGram.containsKey(key)){
					biGram.put(key, new ArrayList<>());
				}
				biGram.get(key).add(s.get(i + 1));
			}
		}
		return biGram;
	}

	/**
	 * triGramMap uses the list of lists to loop though and map two words as the key to one word as the value.
	 * Functionally making it so that when a string of words comes up we can give back a likly next word.
	 * 
	 * @param sentances where the sentances are tokens to be added to the map. 
	 * @return built out HashMap of the TriGram.
	 */
	public HashMap<String, List<String>> triGramMap(List<List<String>> sentances){
		HashMap<String, List<String>> triGram = new HashMap<>();

		for (List<String> s : sentances){
			for (int i = 0; i + 2 < s.size(); i++){
				String key = s.get(i) + " " + s.get(i + 1);
				if(!triGram.containsKey(key)){
					triGram.put(key, new ArrayList<>());
				}
				triGram.get(key).add(s.get(i + 2));
			}
		}
		return triGram;
	}

	/**
	 * FourGramMap uses the list of list to loop though and map three words together as the context for a next word.
	 * This allows the prediction to be more exact ensuring that we are predicting the next word with the most accuracy we can.
	 * 
	 * @param sentances is a list of a list of strings of every word in a text document
	 * @return the hashmap that stores all the predictions
	 */
	public HashMap<String, List<String>> fourGramMap(List<List<String>> sentances){
		HashMap<String, List<String>> fourGram = new HashMap<>();

		for (List<String> s : sentances){
			for (int i = 0; i + 3 < s.size(); i++){
				String key = s.get(i) + " " + s.get(i + 1) + " " + s.get(i + 2);
				if(!fourGram.containsKey(key)){
					fourGram.put(key, new ArrayList<>());
				}
				fourGram.get(key).add(s.get(i + 3));
			}
		}
		return fourGram;
	}

	/**
	 * FiveGramMap uses the list of list to loop though and map four words together as the context for a next word.
	 * This is the highest level of prediction for this program and allows the most context for every next word prediction. 
	 * 
	 * @param sentances takes in the list of list of strings where the strings are every word in a text document. 
	 * @return HashMap that stores the predictions. 
	 */
	public HashMap<String, List<String>> fiveGramMap(List<List<String>> sentances){
		HashMap<String, List<String>> fiveGram = new HashMap<>();

		for (List<String> s : sentances){
			for (int i = 0; i + 4 < s.size(); i++){
				String key = s.get(i) + " " + s.get(i + 1) + " " + s.get(i + 2) + " " + s.get(i + 3);
				if(!fiveGram.containsKey(key)){
					fiveGram.put(key, new ArrayList<>());
				}
				fiveGram.get(key).add(s.get(i + 4));
			}
		}
		return fiveGram;
	}
}