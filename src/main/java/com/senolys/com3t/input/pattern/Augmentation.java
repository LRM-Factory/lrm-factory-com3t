package com.senolys.com3t.input.pattern;

import com.senolys.com3t.input.analysis.core.RecordAnalysisResult;
import com.senolys.com3t.input.format.Metadata;
import com.senolys.com3t.input.format.MetadataVocabulary;

@SuppressWarnings("serial")
public class Augmentation extends BiblioPattern {


    private Boolean relatorCode = false;
    private String function = "";

    public Augmentation() {
        super("AUGMENTATION", 1);
    }

    @Override
    public void evaluate(Metadata v, String data) {

        evaluateRelatorCode(v, data);
    }

    @Override
    public RecordAnalysisResult getWarning() {
        String message = null;

        if (Boolean.TRUE.equals(relatorCode)) {
            message = "RelatorCode" + function;
        }

        if (message != null) {
            return new RecordAnalysisResult("Augmentation", message, this.getLevel());
        } else {
            return null;
        }
    }

    public void evaluateRelatorCode(Metadata v, String data) {

        if (!relatorCode
                && (v.getValue().equals(MetadataVocabulary.SECONDARY_RESP_RELATOR_CODE.name()) ||
                v.getValue().equals(MetadataVocabulary.PRIMARY_RESP_RELATOR_CODE.name()) ||
                v.getValue().equals(MetadataVocabulary.ALTERNATIVE_RESP_RELATOR_CODE.name()))) {
            if (data.equals("ann") || data.equals("020")) {
                function = "Annotator";
                relatorCode = true;
            } else if (data.equals("aft") || data.equals("075")) {
                function = "AuthorOfAfterword";
                relatorCode = true;
            } else if (data.equals("aui") || data.equals("080")) {
                function = "AuthorOfIntroduction";
                relatorCode = true;
            } else if (data.equals("cmm") || data.equals("210")) {
                function = "Commentator";
                relatorCode = true;
            } else if (data.equals("cwt") || data.equals("212")) {
                function = "CommentatorOfText";
                relatorCode = true;
            } else if (data.equals("dto") || data.equals("290")) {
                function = "Dedicator";
                relatorCode = true;
            } else if (data.equals("ill") || data.equals("440")) {
                function = "Illustrator";
                relatorCode = true;
            } else if (data.equals("wam") || data.equals("770")) {
                function = "WriterOfAccompanyingMaterial";
                relatorCode = true;
            } else if (data.equals("wat")) {
                function = "WriterOfAccompanyingText";
                relatorCode = true;
            }
        }
    }

}
