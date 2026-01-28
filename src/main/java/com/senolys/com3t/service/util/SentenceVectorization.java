package com.senolys.com3t.service.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.tensorflow.SavedModelBundle;
import org.tensorflow.Signature;
import org.tensorflow.Tensor;
import org.tensorflow.ndarray.NdArrays;
import org.tensorflow.types.TFloat32;
import org.tensorflow.types.TString;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;


public class SentenceVectorization {

    public String modelPath;
    SavedModelBundle savedModelBundle;
    private final Logger logger = LoggerFactory.getLogger(SentenceVectorization.class);
    private String signatureKey;

    public SentenceVectorization(String modelPath) {
        super();
        this.modelPath = modelPath;
        this.savedModelBundle = SavedModelBundle.load(modelPath, "serve");

        // Afficher le model utilisé
        logger.info("Modèle chargé depuis: {}", modelPath);
        
        // Trouver la signature serving_default
        this.signatureKey = "serving_default";
        boolean signatureFound = false;
        
        // Afficher les détails des signatures disponibles
        logger.info("Signatures disponibles: {}", this.savedModelBundle.signatures().size());
        for (Signature signature : this.savedModelBundle.signatures()) {
            logger.info("Signature: {}", signature.key());
            logger.info("  Entrées: {}", signature.inputNames());
            logger.info("  Sorties: {}", signature.outputNames());
            
            if (signature.key().equals(signatureKey)) {
                signatureFound = true;
                logger.info("Signature serving_default trouvée avec entrées {} et sorties {}", 
                           signature.inputNames(), signature.outputNames());
            }
        }
        
        if (!signatureFound) {
            logger.error("La signature 'serving_default' n'a pas été trouvée dans le modèle!");
        }
    }

    public double[][] embed(String[] values) throws UnsupportedEncodingException {
        // conversion to bytes Tensor
        byte[][] input = new byte[values.length][];
        for (int i = 0; i < values.length; i++) {
            String val = values[i];
            input[i] = val.getBytes(StandardCharsets.UTF_8);
        }
        Tensor<TString> t = TString.tensorOfBytes(NdArrays.vectorOfObjects(input));

        // Utiliser la signature serving_default pour accéder aux opérations
        Tensor<TFloat32> result = null;
        double[][] output = new double[values.length][512];
        
        try {
            result = this.savedModelBundle.function(signatureKey)
                                  .call(t)
                                  .expect(TFloat32.DTYPE);

        // conversion to regular float array
        long[] idx = new long[2];
        for (int i = 0; i < output.length; i++) {
            for (int j = 0; j < output[0].length; j++) {
                idx[0] = i;
                idx[1] = j;
                output[i][j] = result.data().getFloat(idx);
            }
        }
        } finally {
            // Libérer les ressources des tenseurs
            if (t != null) t.close();
            if (result != null) result.close();
        }
        
        return output;
    }

    public void close() {
        this.savedModelBundle.close();
    }
    
    // TODO: TEST ?
    public static void main(String[] args) {
        SentenceVectorization model = new SentenceVectorization("C:\\Users\\HugoDesbiolles\\Downloads\\universal-sentence-encoder-4-java\\universal-sentence-encoder-4-java");
        String[] myStringArray = new String[]{"Hello World", "I am going to be converted to an embedding", "For various NLP tasks"};

        try {
            double[][] vectors = model.embed(myStringArray);
            System.out.println(Arrays.deepToString(vectors).replace("], ", "]\n"));
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
    }
}
