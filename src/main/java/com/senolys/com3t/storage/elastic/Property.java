package com.senolys.com3t.storage.elastic;

import lombok.Data;
import org.springframework.data.elasticsearch.annotations.*;

@Data
public class Property {
	
	@Field(type= FieldType.Text)
	private String uri;
	

	@MultiField(
			mainField = @Field(type= FieldType.Text, fielddata = true),
			otherFields = {
					@InnerField(suffix = "verbatim", type = FieldType.Keyword)
			}
	)
	private String value;

	public Property(String uri, String value) {
		super();
		this.uri = uri;
		this.value = value;
	}

	public Property() {
		super();
	}
	
	@Override
	public String toString() {
		return "Property [uri=" + uri + ", value=" + value + "]";
	}
	
	public String cleanedUri(){
		return uri.substring(uri.lastIndexOf("/")+1);
	}

	public String getUri() {
		return uri;
	}

	public void setUri(String uri) {
		this.uri = uri;
	}

	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	/**
	 * Get the first part of the UNIMARC code
	 * @return
	 */
	public String getTag(){
		return uri.substring(0, uri.indexOf("$"));
	}

	/**
	 * Get the second part of the UNIMARC code
	 * @return
	 */
	public String getCode(){
		return uri.substring(uri.indexOf("$")+1);
	}

}
