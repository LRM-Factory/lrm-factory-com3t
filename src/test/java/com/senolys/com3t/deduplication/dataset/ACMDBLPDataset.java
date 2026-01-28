package com.senolys.com3t.deduplication.dataset;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.core.io.ClassPathResource;

import com.senolys.com3t.deduplication.model.Dataset;
import com.senolys.com3t.deduplication.model.Entity;
import com.senolys.com3t.deduplication.model.Pair;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

public class ACMDBLPDataset extends Dataset {

    private static final Logger logger = Logger.getLogger(ACMDBLPDataset.class.getName());

    public void evaluate(List<Pair> toEvaluate) {


        logger.info("[COMET - Deduplication Test] Evaluation...");

        List<Pair> perfect = new ArrayList<Pair>();
        CSVParser parserExpert = null;
        Reader readerExpert = null;
        try {
            logger.info("[COMET - Deduplication Test] Preparing Expert...");

            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource resource = resolver.getResource("/data/DBLP-ACM_perfectMapping.csv");
            File data = resource.getFile();
            InputStream expert = new FileInputStream(data);
            readerExpert = new InputStreamReader(expert, StandardCharsets.UTF_8);
            parserExpert = new CSVParser(readerExpert,
                    CSVFormat.EXCEL.withHeader());

            Set<String> columnsExpert = parserExpert.getHeaderMap().keySet();

            for (final CSVRecord record : parserExpert) {
                Entity ep1 = new Entity();
                Entity ep2 = new Entity();
                for (Iterator<String> iterator = columnsExpert.iterator(); iterator
                        .hasNext(); ) {
                    String colexp = iterator.next();
                    // Add the mapping and it reverse
                    if (ep1.getKey() == null) {
                        ep1.setKey(clean(record.get(colexp)));
                    } else {
                        ep2.setKey(clean(record.get(colexp)));
                    }
                }
                perfect.add(new Pair(ep1, ep2));
                this.setExpectedNumberMap(this.getExpectedNumberMap() + 1);
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                parserExpert.close();
                readerExpert.close();
            } catch (IOException e) {
                e.printStackTrace();
            }

        }

        logger.info("[COMET - Deduplication Test] Launching evaluation matching...");
        int goodMap = 0;
        int badMap = 0;
        for (Iterator<Pair> iterator = toEvaluate.iterator(); iterator
                .hasNext(); ) {
            Pair p = iterator.next();

            Entity e1 = p.getE1();
            Entity e2 = p.getE2();

            if (p != null && e1 != null && e2 != null) {
                String key = e1.getAttributes().get("id");

                String ref = e2.getAttributes().get("id");

                // logger.info("To check key "+key);
                // logger.info("To check ref "+ref);

                List<Pair> match = perfect
                        .stream()
                        .filter(pair -> {

                            if (pair != null) {
                                Entity ep1 = pair.getE1();
                                Entity ep2 = pair.getE2();
                                if (ep1 != null && ep2 != null && key != null
                                        && ref != null) {

                                    return (key.equals(ep2.getKey()) && ref
                                            .equals(ep1.getKey()))
                                            || (key.equals(ep1.getKey()) && ref
                                            .equals(ep2.getKey()));
                                } else {
                                    return false;
                                }
                            } else {
                                return false;
                            }
                        }).collect(Collectors.toList());

                if (match.size() > 0) {
                    goodMap++;
                } else {
                    badMap++;
                }
            }

        }

        logger.info("[COMET - Deduplication Test] Expected Maps : " + this.getExpectedNumberMap());
        logger.info("[COMET - Deduplication Test] Good Maps : " + goodMap);
        logger.info("[COMET - Deduplication Test] Bad Maps : " + badMap);

    }

    @Override
    public void initialize() throws IOException {

        // Reading ACM
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource resource = resolver.getResource("/dataset/DBLP-ACM/ACM.csv");
        File data = resource.getFile();
        InputStream acm = new FileInputStream(data);
        final Reader readerACM = new InputStreamReader(acm, StandardCharsets.UTF_8);
        final CSVParser parserACM = new CSVParser(readerACM,
                CSVFormat.EXCEL.withHeader());
        Set<String> columnsACM = parserACM.getHeaderMap().keySet();
        try {
            for (final CSVRecord record : parserACM) {
                Entity e = new Entity();
                e.setOrigin("acm");
                String uniqKey = "";
                for (Iterator<String> iterator = columnsACM.iterator(); iterator
                        .hasNext(); ) {
                    String col = clean(iterator.next());
                    String value = record.get(col);
                    // Attribute a = new Attribute(col, record.get(col));
                    uniqKey += value;
                    e.getAttributes().put(col, clean(value));
                    if (this.getMatchingAttrs().contains(col)) {
                        e.getMatchingKeys().add(this.getMatchingAttrs().indexOf(col),
                                value);
                    }
                }
                // logger.info("MK : "+e.getMatchingKeyAsString());
                e.setKey(uniqKey);
                this.getData().add(e);

            }
        } finally {
            parserACM.close();
            readerACM.close();
        }

        // Reading DBLP
        resource = resolver.getResource("/dataset/DBLP-ACM/DBLP2.csv");
        data = resource.getFile();
        InputStream dblp = new FileInputStream(data);
        final Reader readerDBLP = new InputStreamReader(dblp, StandardCharsets.UTF_8);
        final CSVParser parserDBLP = new CSVParser(readerDBLP,
                CSVFormat.EXCEL.withHeader());
        Set<String> columnsDBLP = parserDBLP.getHeaderMap().keySet();
        try {
            for (final CSVRecord record : parserDBLP) {
                Entity e = new Entity();
                e.setOrigin("dblp");
                String uniqKey = "";
                for (Iterator<String> iterator = columnsDBLP.iterator(); iterator
                        .hasNext(); ) {
                    String col = clean(iterator.next());
                    String value = record.get(col);
                    // Attribute a = new Attribute(col, record.get(col));
                    uniqKey += value;
                    e.getAttributes().put(col, clean(value));
                    if (this.getMatchingAttrs().contains(col)) {
                        e.getMatchingKeys().add(this.getMatchingAttrs().indexOf(col),
                                value);
                    }
                }
                e.setKey(uniqKey);
                this.getData().add(e);
            }
        } finally {
            parserDBLP.close();
            readerDBLP.close();
        }
    }
}
