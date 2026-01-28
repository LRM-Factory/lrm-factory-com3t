package com.senolys.com3t.io;

public class QuickProjectRequest {
	
	private String marc;
	
	private String format;

	public QuickProjectRequest() {
		super();
		marc = example();
		format = "UNIMARC";
	}

	@Override
	public String toString() {
		return "QuickProjectRequest [marc=" + marc + ", format=" + format + "]";
	}
	
	public static String example(){
		String example = "";
		example = example.concat("<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?> \n");
		example = example.concat("<!-- Examples of records provided for the demonstration. Try-it! --> \n");
		example = example.concat("<collection xmlns=\"http://www.loc.gov/MARC21/slim\"> \n");
		example = example.concat("<record> \n");
		example = example.concat("<leader>01171cam a2200277   450 </leader> \n");
		example = example.concat("<datafield tag=\"200\" ind1=\"0\" ind2=\" \"> \n");
		example = example.concat("<subfield code=\"a\">The Da Vinci code</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("<datafield tag=\"210\" ind1=\" \" ind2=\" \"> \n");
		example = example.concat("<subfield code=\"c\">Doubleday (New York), </subfield> \n");
		example = example.concat("<subfield code=\"d\">2003.</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("<datafield tag=\"300\" ind1=\" \" ind2=\" \"> \n");
		example = example.concat("<subfield code=\"a\">http://catalogue.bnf.fr/ark:/12148/cb39151404j</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("<datafield tag=\"336\" ind1=\" \" ind2=\" \"> \n");
		example = example.concat("<subfield code=\"a\">http://catalogue.bnf.fr/ark:/12148/cb39151404j</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("<datafield tag=\"700\" ind1=\" \" ind2=\"0\"> \n");
		example = example.concat("<subfield code=\"a\">Brown</subfield> \n");
		example = example.concat("<subfield code=\"b\">Dan</subfield> \n");
		example = example.concat("<subfield code=\"4\">author</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("</record> \n");
		
		// O Alquimista
		example = example.concat("<record> \n");
		example = example.concat("<leader>00801cam  2200264   450 </leader> \n");
		example = example.concat("<controlfield tag=\"001\">528877</controlfield> \n");
		example = example.concat("<datafield ind1=\" \" ind2=\" \" tag=\"021\"> \n");
		example = example.concat("<subfield code=\"a\">PT</subfield> \n");
		example = example.concat("<subfield code=\"b\">62274/93</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("<datafield ind1=\" \" ind2=\" \" tag=\"095\"> \n");
		example = example.concat("<subfield code=\"a\">PTBN00731928</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("<datafield ind1=\" \" ind2=\" \" tag=\"100\"> \n");
		example = example.concat("<subfield code=\"a\">19950523d1995    m  y0pory0103    ba</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("<datafield ind1=\"0\" ind2=\" \" tag=\"101\"> \n");
		example = example.concat("<subfield code=\"a\">por</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("<datafield ind1=\" \" ind2=\" \" tag=\"102\"> \n");
		example = example.concat("<subfield code=\"a\">PT</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("<datafield ind1=\" \" ind2=\" \" tag=\"105\"> \n");
		example = example.concat("<subfield code=\"a\">a   z   001ay</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("<datafield ind1=\" \" ind2=\" \" tag=\"106\"> \n");
		example = example.concat("<subfield code=\"a\">r</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("<datafield ind1=\"1\" ind2=\" \" tag=\"200\"> \n");
		example = example.concat("<subfield code=\"a\">O alquimista</subfield> \n");
		example = example.concat("<subfield code=\"f\">Paulo Coelho</subfield> \n");
		example = example.concat("<subfield code=\"g\">rev. Maria Manuela Garcia Cruz</subfield> \n");
		example = example.concat("<subfield code=\"g\">ill. João Batel</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("<datafield ind1=\" \" ind2=\" \" tag=\"205\"> \n");
		example = example.concat("<subfield code=\"a\">5a ed</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("<datafield ind1=\" \" ind2=\" \" tag=\"210\"> \n");
		example = example.concat("<subfield code=\"a\">Lisboa</subfield> \n");
		example = example.concat("<subfield code=\"c\">Pergaminho,</subfield> \n");
		example = example.concat("<subfield code=\"d\">1995</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("<datafield ind1=\" \" ind2=\" \" tag=\"215\"> \n");
		example = example.concat("<subfield code=\"a\">245, [4] p.</subfield> \n");
		example = example.concat("<subfield code=\"c\">il.</subfield> \n");
		example = example.concat("<subfield code=\"d\">23 cm</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("<datafield ind1=\" \" ind2=\" \" tag=\"675\"> \n");
		example = example.concat("<subfield code=\"a\">821.134.3(81)-31&quot;19/20&quot;</subfield> \n");
		example = example.concat("<subfield code=\"v\">BN</subfield> \n");
		example = example.concat("<subfield code=\"z\">por</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("<datafield ind1=\" \" ind2=\"1\" tag=\"700\"> \n");
		example = example.concat("<subfield code=\"a\">Coelho,</subfield> \n");
		example = example.concat("<subfield code=\"b\">Paulo,</subfield> \n");
		example = example.concat("<subfield code=\"f\">1947-</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("<datafield ind1=\" \" ind2=\"1\" tag=\"702\"> \n");
		example = example.concat("<subfield code=\"a\">Cruz,</subfield> \n");
		example = example.concat("<subfield code=\"b\">Maria Manuela Garcia da</subfield> \n");
		example = example.concat("<subfield code=\"4\">640</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("<datafield ind1=\" \" ind2=\"1\" tag=\"702\"> \n");
		example = example.concat("<subfield code=\"a\">Batel,</subfield> \n");
		example = example.concat("<subfield code=\"b\">João</subfield> \n");
		example = example.concat("<subfield code=\"4\">440</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("<datafield ind1=\" \" ind2=\"0\" tag=\"801\"> \n");
		example = example.concat("<subfield code=\"a\">PT</subfield> \n");
		example = example.concat("<subfield code=\"b\">BN</subfield> \n");
		example = example.concat("<subfield code=\"g\">RPC</subfield> \n");
		example = example.concat("</datafield> \n");
		example = example.concat("</record> \n");
		

		example = example.concat("</collection> \n");
		return example;
	}

	public String getMarc() {
		return marc;
	}

	public void setMarc(String marc) {
		this.marc = marc;
	}

	public String getFormat() {
		return format;
	}

	public void setFormat(String format) {
		this.format = format;
	}
}
