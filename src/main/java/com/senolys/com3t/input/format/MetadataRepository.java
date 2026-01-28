package com.senolys.com3t.input.format;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MetadataRepository {

	private List<Metadata> fields;

	public Metadata getMetadataFromName(final String name) {

		for (final Metadata metadata2 : fields) {
			final Metadata metadata = metadata2;
			if (metadata.getValue().equals(name)) {
				return metadata;
			}
		}
		return null;
	}

	public Metadata getMetadataFromCode(final String code) {

		for (final Metadata metadata2 : fields) {
			final Metadata metadata = metadata2;
			if (metadata.getCode() != null && metadata.getCode().equals(code)) {
				return metadata;
			}
		}
		return null;
	}

	public String getFieldCode(final String datafield, final String subfield) {
		return datafield + "$" + subfield;
	}

	public String getFieldCode(final String datafield, final String subfield, final String ind1, final String ind2) {
		return datafield + "$" + subfield + "#" + ind1 + "#" + ind2;
	}

}
