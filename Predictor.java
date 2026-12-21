import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.io.File;
import java.util.ArrayList;
import java.io.FileNotFoundException;
import java.util.Scanner;


/**
 * predictor class contains the main where the program runs from 
 * along with the printFileNames, predictNextWord, and mostFrequent methods. 
 * 
 */
public class Predictor{
	/**
	 * Main method takes in the peramaters from the start line in the terminal. 
	 * This method gives error codes if the files do not have the requirements.
	 * Along with this the method also goes through the files and uses the text to train the mini ai which lives in the bi and tri grams.
	 * 
	 * @param args arguments from the starting comand line prompt
	 */
	public static void main(String[] args) {
		if (args.length < 1) {
            System.err.println("Usage: java ListFiles <directory-path>");
            return;
        }
        File dir = new File(args[0]);
		if (!dir.exists() || !dir.isDirectory()) {
		    System.err.println("Error: " + args[0] + " is not a valid directory.");
		    return;
		}
        printFileNames(args[0]);

		//code for the evaluation of the text predictor
		NGramModel model = new NGramModel();

        ArrayList<List<String>> fileSentences = new ArrayList<>();
        if (args.length == 2){
        	String filePath = args[1];

		    try {
		        List<String> tokens = TextProcessor.fileToToken(filePath);
		        fileSentences.addAll(TextProcessor.tokensToSentances(tokens));
		    } catch (FileNotFoundException e) {
		        System.err.println("Could not read " + filePath);
		    }
        }

        
		//taking in all the sentances from the input texts
		List<List<String>> allSentences = new ArrayList<>();
		int fileCount = 0;

		for (File f : dir.listFiles()) {
		    if (!f.isFile()) continue;
		    try {
		        List<String> tokens = TextProcessor.fileToToken(f.getPath());
		        allSentences.addAll(TextProcessor.tokensToSentances(tokens));
		        fileCount++;
		    } catch (FileNotFoundException e) {
		        System.err.println("Could not read " + f.getName());
		    }
		}
		if (fileCount < 10) {
    		System.out.println("WARNING: fewer than 10 files found.");
		}

		//display stats
		int totalTokens = 0;
		for (List<String> s : allSentences) {
			totalTokens += s.size() - 1;
		}
		System.out.println("Files read: " + fileCount);
		System.out.println("Total tokens: " + totalTokens);
		System.out.println();

		HashMap<String, List<String>> bi = model.biGramMap(allSentences);
		HashMap<String, List<String>> tri = model.triGramMap(allSentences);
		HashMap<String, List<String>> four = model.fourGramMap(allSentences);
		HashMap<String, List<String>> five = model.fiveGramMap(allSentences);

		if (args.length == 2){
			System.out.println("Evaluating on: " + args[1]);
			evaluation(fileSentences, bi, tri);			
		}

		System.out.println();
		//loop for user entered context
		Scanner in = new Scanner(System.in);
		while (true) {
		    System.out.print("Your text: ");
		    if (!in.hasNextLine()) break;
		    String input = in.nextLine();
		    if (input.trim().equalsIgnoreCase("quit")) break;

		    predictNextWord(input, bi, tri, four, five);
		}
		System.out.println("Goodbye!");
	}

	/**
	 * The printFileNames method returns to the user all the files within the dictionary that they provided. 
	 * This helps remind the user what files they are adding in
	 * 
	 * @param directoryPath the file path to find the files we are reading from
	 */
	public static void printFileNames(String directoryPath) {
        File directory = new File(directoryPath);
        File[] files = directory.listFiles();

        if (files == null) {
            System.err.println("Cannot read directory: " + directoryPath);
            return;
        }

        for (File file : files) {
            if (file.isFile()) {
                System.out.println(file.getName());
            }
        }
    }
    /**
	 * Predicts the most likely next word for the given text.
	 * tries all 4 different N-Gram maps displaying what are the three most likely next words.
	 * Uses the ProbabilityCalculator class to display what three word's should be next.
	 *
	 * @param input the raw text typed by the user (may be empty)
	 * @param bi    the bigram map
	 * @param tri   the trigram map
	 * @param four  the Four-Gram map
	 * @param five  the Five-Gram map	 
	 */
	public static void predictNextWord(String input, HashMap<String, List<String>> bi, HashMap<String, List<String>> tri, HashMap<String, List<String>> four, HashMap<String, List<String>> five) {
	    List<String> tokens = TextProcessor.tokenize(input);


	    int start = 0;
	    for (int i = 0; i < tokens.size(); i++) {
	        String t = tokens.get(i);
	        if (t.equals(".") || t.equals("!") || t.equals("?")) {
	            start = i + 1;
	        }
	    }
	    List<String> context = new ArrayList<>(tokens.subList(start, tokens.size()));
	    if (context.isEmpty()) {
	        context.add("<s>");
	    }

		int n = context.size();
		List<HashMap<String, List<String>>> maps = List.of(five, four, tri, bi);
		String[] labels = {"Five-Gram", "Four-Gram", "Tri-Gram", "Bi-Gram"};
		int[] orders = {4, 3, 2, 1};

		List<String> options = null;
		String label = "";

		for (int i = 0; i < maps.size(); i++) {
		    if (n < orders[i]) continue;
		    options = maps.get(i).get(lastWords(context, orders[i]));
		    if (options != null) {
		        label = labels[i];
		        break;
		    }
		}

		if (options == null) {
		    System.out.println("No prediction available.");
		} else {
		    new ProbabilityCalculator().probability(options, label);
		}
	}

	/**
	 * evaluation takes in three parameters and uses a input file to test how effective the mini AI model is.
	 * Using the prediction methods it tests the trainned Tri-gram and Bi-Gram to see how many next word predictions it gets correct.
	 * 
	 * @param fileSentences takes in a list of a list of strings and uses that to test what should come next.
	 * @param bi takes in the trainned Bi-gram for testing.
	 * @param tri takes in the trainned Tri-gram for testing.
	 */
	public static void evaluation(ArrayList<List<String>> fileSentences, HashMap<String, List<String>> bi, HashMap<String, List<String>> tri){
		int biAccuracy = 0;
		int triAccuracy = 0;
		int wordCount = 0;
		for (List<String> s: fileSentences){
		    // w is the word being predicted; index 0 is the <s> marker, so start at 1
		    for (int w = 1; w < s.size(); w++){
		    	String actual = s.get(w);
		    	wordCount++;

		    	String biPredict = biPrediction(s.get(w - 1), bi);
		    	if (actual.equals(biPredict)){
		    		biAccuracy++;
		    	}

		    	// the first word only has <s> before it, so the trigram falls back to the bigram
		    	String triPredict = biPredict;
		    	if (w >= 2){
		    		triPredict = triPrediction(s.get(w - 2) + " " + s.get(w - 1), tri, bi);
		    	}
		    	if (actual.equals(triPredict)){
		    		triAccuracy++;
		    	}
		    }
		}
		if (wordCount > 0){
			System.out.println("Predictions made: " + wordCount);
			System.out.printf("Accuracy (trigram with fallback): %.1f%%%n", 100.0 * triAccuracy / wordCount);
			System.out.printf("Accuracy (bigram only): %.1f%%%n", 100.0 * biAccuracy / wordCount);
		} else {
			System.out.println("nothing to compare");
		}
	}

	/**
	 * biPrediction takes in the context and uses only the Bi-gram to predict the next word.
	 * This method calls mostFrequent to identify what word should come next.
	 * 
	 * @param context is the context for what word should come next.
	 * @param bi is the Bi-gram we are testing. 
	 * @return a String of what word is most likly to come next.
	 */
	public static String biPrediction(String context, HashMap<String, List<String>> bi){
		ProbabilityCalculator calc = new ProbabilityCalculator();
		List<String> options = bi.get(context);
		if (options != null){
			return calc.mostFrequent(options);
		}
		return null;
	}

	/**
	 * triPrediction takes in the context of what comes next in the form of a String so that we can test the Tri-gram first.
	 * If the Tri-gram returns no prediction it falls back to the bi-Gram where the method takes just the last word of the inputed String.
	 * 
	 * @param context is a string of two words seperated by a space.
	 * @param tri is the tri-gram we are testing on.
	 * @param bi is the fallback bi-gram we test on.
	 * @return the output the most likly next word of either the Tri-gram or Bi-gram.
	 */
	public static String triPrediction(String context, HashMap<String, List<String>> tri, HashMap<String, List<String>> bi){
		ProbabilityCalculator calc = new ProbabilityCalculator();
		List<String> triOptions = tri.get(context);
		if(triOptions != null){
			return calc.mostFrequent(triOptions);
		}
		List<String> tokens = TextProcessor.tokenize(context);
		int n = tokens.size();
		List<String> biOptions = bi.get(tokens.get(n -1));
		if (biOptions != null){
			return calc.mostFrequent(biOptions);
		}
		return null;
	}

	/**
	 * lastWords assists the predict next word method where it returns a String of an ArrayList concated with spaces.
	 * 
	 * @param context the words to be added together
	 * @param count gives how many words need to be added together
	 * @return a string of the words combined into one string
	 */
	private static String lastWords(List<String> context, int count) {
    	return String.join(" ", context.subList(context.size() - count, context.size()));
	}
}