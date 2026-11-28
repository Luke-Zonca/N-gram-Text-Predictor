# N-Gram Text Predictor

A small-scale version of the idea behind the text prediction in Large Language Models (LLMs).

## How it works

The predictor reads training text and stores each context string as a key in a `HashMap`. Each key maps to a list of the words that followed that context. To predict the next word, it looks up the current context and picks the most likely word from that list.

The model is a **5-gram** model: 4 words of context go in, and 1 predicted word comes out. More context generally means more accurate predictions. If the 5-gram model has no prediction for a context, it **backs off** to the next smaller model:

5-gram → 4-gram → trigram → bigram

This lets the predictor give a reasonable next word most of the time, even when it isn't the best one.

## Running it

Compile:

```
javac Predictor.java
```

Run without evaluation:

```
java Predictor <training_file>.txt
```

Run with evaluation:

```
java Predictor <training_file>.txt <test_file>.txt
```

## Evaluation

The evaluation uses a separate text that was not part of the training data. The predictor tries to predict each word in the test text using the trained model, and correct predictions are counted. It then reports the accuracy percentage for each model (5-gram, 4-gram, trigram, bigram) so you can compare how effective each one is.


# Important Information 

To add more text to the training data add them to the text folder or when in the terminal enter the file path to your other texts.