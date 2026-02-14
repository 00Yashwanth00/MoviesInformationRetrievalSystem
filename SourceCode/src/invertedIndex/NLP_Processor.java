package invertedIndex;

import edu.stanford.nlp.ling.CoreAnnotations;
import edu.stanford.nlp.ling.CoreLabel;
import edu.stanford.nlp.pipeline.Annotation;
import edu.stanford.nlp.pipeline.StanfordCoreNLP;
import edu.stanford.nlp.util.CoreMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Set;

public class NLP_Processor implements TextProcessor {

    private static final StanfordCoreNLP pipeline;
    private static final Set<String> STOP_WORDS = Set.of(
            "a","an","the","is","are","was","were","and","or","of","to","in","on","for","with","by"
    );

    static {
        Properties props = new Properties();
        props.setProperty("annotators", "tokenize,ssplit,pos,lemma");
        pipeline = new StanfordCoreNLP(props);
    }

    @Override
    public List<String> process(String text) {

        // remove hidden control characters
        text = text.replaceAll("[^\\p{Print}\\s]", "");

        List<String> result = new ArrayList<>();
        Annotation doc = new Annotation(text);
        pipeline.annotate(doc);

        for (CoreMap sentence : doc.get(CoreAnnotations.SentencesAnnotation.class)) {
            for (CoreLabel token : sentence.get(CoreAnnotations.TokensAnnotation.class)) {

                String lemma =
                        token.get(CoreAnnotations.LemmaAnnotation.class).toLowerCase();

                if (STOP_WORDS.contains(lemma)) continue;
                if (!lemma.matches("[a-z0-9]+")) continue;

                result.add(lemma);
            }
        }
        return result;
    }

}
