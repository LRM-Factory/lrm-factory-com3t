package com.senolys.com3t.input.analysis.model;

import com.google.common.base.CharMatcher;
import com.google.common.collect.Iterables;
import com.senolys.com3t.service.util.MarcFieldTriple;
import com.senolys.com3t.service.util.MarcTransformerUtil;
import com.senolys.com3t.storage.elastic.ElasticRecord;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.marc4j.marc.ControlField;
import org.marc4j.marc.DataField;
import org.marc4j.marc.Record;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.StringJoiner;

@Data
@AllArgsConstructor
public class DocumentRecord {

    private Long id;

    private String project;

    private String controlNumber;

    private List<Datafield> datafields;

    private String searchField;

    public DocumentRecord() {
        super();
        this.datafields = new ArrayList<>();
    }

    public DocumentRecord(ElasticRecord elasticRecord) {
        this.id = 0L;
        this.controlNumber = elasticRecord.getRecordId();
        this.project = elasticRecord.getProject();
        this.datafields = elasticRecord.getDatafields().stream().map(Datafield::new).toList();
    }

    public static DocumentRecord from(Record record, String projectId) {
        DocumentRecord.Builder builder = new DocumentRecord.Builder();
        builder.id = new Random().nextLong();

        for (DataField df : record.getDataFields()) {

            // Must create one new transformer for each area (datafield)
            MarcTransformerUtil marcFieldsTransformer = new MarcTransformerUtil();

            List<Subfield> sfs = new ArrayList<>();
            MarcFieldTriple triple;
            String newTag = df.getTag();
            for (org.marc4j.marc.Subfield sf : df.getSubfields()) {
                String data = CharMatcher.javaIsoControl().removeFrom(sf.getData());
                triple = marcFieldsTransformer.updateField(df.getTag(), String.valueOf(sf.getCode()), data);
                if (triple != null) {
                    newTag = triple.getTag();
                    sfs.add(new Subfield(String.valueOf(triple.getCode()), triple.getData()));
                }
            }

            // If a 7XX doesn't have a relator code set default
            if (df.getTag().startsWith("7")) {
                boolean hasRelatorCode = sfs.stream().anyMatch(it -> it.getCode().equals("4"));
                if (!hasRelatorCode) {
                    sfs.add(new Subfield("4", "070"));
                }
            }

            if (!sfs.isEmpty()) {
                builder.addField(newTag, sfs);
            }
        }

        for (ControlField f : record.getControlFields()) {
            String data = CharMatcher.javaIsoControl().removeFrom(f.getData());
            builder.addField(f.getTag(), new Subfield("a", data));
        }

        builder.controlNumber = record.getControlNumber();
        builder.project = projectId;
        return builder.build();
    }


    @Data
    @AllArgsConstructor
    public static class Builder {

        private Long id;

        private String project;

        private String controlNumber;

        private List<Datafield> datafields;

        public Builder() {
            super();
            this.datafields = new ArrayList<>();
        }

        public void addField(String tag, List<Subfield> subfields) {
            datafields.add(new Datafield(tag, subfields));
        }

        public void addField(String tag, Subfield subfield) {
            List<Subfield> subfields = new ArrayList<>();
            subfields.add(subfield);
            datafields.add(new Datafield(tag, subfields));
        }

        public DocumentRecord build() {
            return new DocumentRecord(id, project, controlNumber, datafields, buildSearchField());
        }

        private String buildSearchField() {
            StringJoiner sj = new StringJoiner(" ");
            // title
            sj.add(valueOf("200", "a"));
            //author (unstructured)
            sj.add(valueOf("200", "f"));
            // ISBN
            sj.add(valueOf("010", "a"));
            // ISSN
            sj.add(valueOf("011", "a"));
            sj.add(valueOf("003", "a"));
            sj.add(valueOf("001", "a"));

            return sj.toString();
        }

        private String valueOf(String tag, String code) {
            Datafield df = Iterables.tryFind(datafields, input -> input.getTag().equals(tag)).orNull();
            if (df == null) return "";
            return df.valueOf(code);
        }


    }

}
