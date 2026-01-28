package com.senolys.com3t.migration.rdf;

import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;

import com.senolys.com3t.model.dto.Outcoming;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.vocabulary.SKOS;

public class RDFUtils {
	
	public static Model initializeRDFModel(Outcoming outcoming){
		Model model = ModelFactory.createDefaultModel();
		model.setNsPrefix("rdac", outcoming.RDA + "/"+outcoming.catClass+ "/");
		model.setNsPrefix("rdaa", outcoming.RDA + "/"+outcoming.catAgent+ "/");
		model.setNsPrefix("rdap", outcoming.RDA + "/"+outcoming.catPlace+ "/");
		model.setNsPrefix("rdaw", outcoming.RDA + "/"+outcoming.catWork+ "/");
		model.setNsPrefix("rdae", outcoming.RDA + "/"+outcoming.catExpression+ "/");
		model.setNsPrefix("rdam", outcoming.RDA + "/"+outcoming.catManifestation+ "/");
		model.setNsPrefix("rdan", outcoming.RDA + "/"+outcoming.catNomen+ "/");
		model.setNsPrefix("rdai", outcoming.RDA + "/"+outcoming.catItem+ "/");
		model.setNsPrefix("rdau", outcoming.RDA + "/"+outcoming.catUnconstraingned+ "/");
		model.setNsPrefix("rdax", outcoming.RDA + "/"+outcoming.catRDA+ "/");

		model.setNsPrefix("rdaad", outcoming.RDA + "/"+outcoming.catAgent+ "/datatype/");
		model.setNsPrefix("rdapd", outcoming.RDA + "/"+outcoming.catPlace+ "/datatype/");
		model.setNsPrefix("rdawd", outcoming.RDA + "/"+outcoming.catWork+ "/datatype/");
		model.setNsPrefix("rdaed", outcoming.RDA + "/"+outcoming.catExpression+ "/datatype/");
		model.setNsPrefix("rdamd", outcoming.RDA + "/"+outcoming.catManifestation+ "/datatype/");
		model.setNsPrefix("rdand", outcoming.RDA + "/"+outcoming.catNomen+ "/datatype/");
		model.setNsPrefix("rdaid", outcoming.RDA + "/"+outcoming.catItem+ "/datatype/");
		model.setNsPrefix("rdaxd", outcoming.RDA + "/"+outcoming.catRDA+ "/datatype/");
		
		// When the relation leads to another entity
		model.setNsPrefix("rdaao", outcoming.RDA + "/"+outcoming.catAgent+ "/object/");
		model.setNsPrefix("rdapo", outcoming.RDA + "/"+outcoming.catPlace+ "/object/");
		model.setNsPrefix("rdawo", outcoming.RDA + "/"+outcoming.catWork+ "/object/");
		model.setNsPrefix("rdaeo", outcoming.RDA + "/"+outcoming.catExpression+ "/object/");
		model.setNsPrefix("rdamo", outcoming.RDA + "/"+outcoming.catManifestation+ "/object/");
		model.setNsPrefix("rdano", outcoming.RDA + "/"+outcoming.catNomen+ "/object/");
		model.setNsPrefix("rdaio", outcoming.RDA + "/"+outcoming.catItem+ "/object/");
		model.setNsPrefix("rdaxo", outcoming.RDA + "/"+outcoming.catRDA+ "/object/");
		
		model.setNsPrefix("frbrer", outcoming.FRBRER + "/");
		model.setNsPrefix("frsad", outcoming.FRSAD + "/");
		model.setNsPrefix("dbpedia", outcoming.DBPEDIA + "/");
		model.setNsPrefix("foaf", outcoming.FOAF + "/");
		model.setNsPrefix("rdvocab", outcoming.RDVOCAB + "/");
		model.setNsPrefix("skos", SKOS.getURI());
		model.setNsPrefix("com3T", "http://com3t.io/");
		
		return model;
		
	}
	
	public static void writeRDFFile(Model model, String path, Integer part){
		
		Writer w1;
		try {
			w1 = new FileWriter(path+"_"+part+".xml");
			model.write(w1, "RDF/XML-ABBREV");
			w1.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

}
