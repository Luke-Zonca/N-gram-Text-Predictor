import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Scanner;


/**
 * TextProcessor is a class that contains the methods: Tokenize, fileToToken, and tokensToSentence.
 * These methods are used to parse through a file and gather all the tokens.
 */
public class TextProcessor{

	/**
	 * Splits text into lowercase words and sentence-ending punctuation.
	 *
	 * @param text the raw text to tokenize
	 * @return the tokens in order
	 */
	public static List<String> tokenize(String text) {
	    // Lowercase, and replace curly apostrophes (’) with straight ones (')
	    text = text.toLowerCase().replace('\u2019', '\'');

	    List<String> tokens = new ArrayList<>();
	    Matcher matcher = Pattern.compile("[a-z]+(?:'[a-z]+)*|[.,;:!?]").matcher(text);
	    while (matcher.find()) {
	        tokens.add(matcher.group());
	    }
	    return tokens; // store returned list of tokens into an ArrayList 
	}

	/**
	 * fileToToken takes in the file path and returns out a ArrayList of all the sentances within the file.
	 * 
	 * @param file this is the input file
	 * @return the ArrayList of strings
	 */
	public static List<String> fileToToken(String file) throws FileNotFoundException{
		Scanner scnr = new Scanner(new File(file), "UTF-8");
		List<String> tokens = new ArrayList<>();

		while (scnr.hasNextLine()){
			String word = scnr.nextLine();
			tokens.addAll(tokenize(word));
		}
		scnr.close();
		return tokens;
	}

	/**
	 * tokensToSentences takes in a ArrayList of sentences and returns a ArrayList of an ArrayList of strings where each string is a word.
	 * This functionally makes it much easier to iterate though.
	 * 
	 * @param tokens this is the ArrayList of sentences that we want to tokenize.
	 * @return the list of a list of strings.
	 */
	public static List<List<String>> tokensToSentances(List<String> tokens){
		List<List<String>> sentences = new ArrayList<>();
		ArrayList<String> curr = new ArrayList<>();

		for (String token : tokens){
			if(token.equals(".") || token.equals("!") || token.equals("?")){
				if (curr.isEmpty()) continue;
				curr.add(token);
				curr.add(0, "<s>");
				sentences.add(curr);
				curr = new ArrayList<>();
			} else {
				curr.add(token);
			}
		}
		if (!curr.isEmpty()){
			curr.add(0, "<s>");
			sentences.add(curr);
		}
		return sentences;
	}
}