package com.senolys.com3t.migration.process.dataset;

import java.io.IOException;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import com.senolys.com3t.deduplication.model.Dataset;
import com.senolys.com3t.deduplication.model.Entity;
import com.senolys.com3t.migration.model.out.MigrationAttribute;
import com.senolys.com3t.migration.model.out.MigrationEntity;

public class EntityResolutionDataset extends Dataset {

	private final List<MigrationEntity> entities;

	private final String entityType;

	public EntityResolutionDataset(String entityType,
			List<MigrationEntity> entities, LinkedList<String> blockingAttrs,
			LinkedList<String> matchingAttrs) throws IOException {
		super();
		this.entities = entities;
		this.entityType = entityType;
		this.getBlockingAttrs().addAll(blockingAttrs);
		this.getMatchingAttrs().addAll(matchingAttrs);
		initialize();
	}

	@Override
	public void initialize() throws IOException {

		for (Iterator<MigrationEntity> iterator = entities.iterator(); iterator
				.hasNext();) {
			MigrationEntity me = iterator.next();

			// System.out.println("XX "+me.getIdentifier());

			// if we find an entity concerned by this dataset
			if (me.getType().equals(entityType)) {
				Entity e = new Entity();

				// e.setKey(clean(r.getIdentifier()));

				e.setKey(me.getIdentifier());

				for (Iterator<MigrationAttribute> iterator2 = me
						.getAttributes().iterator(); iterator2.hasNext();) {
					MigrationAttribute ma = iterator2
							.next();

					e.getAttributes().put(ma.getIdentifier(), ma.getData());
					if (getMatchingAttrs().contains(ma.getIdentifier())) {
						if (e.getMatchingKeys().size() < getMatchingAttrs()
								.indexOf(ma.getIdentifier())) {
							for (int i = 0; i < getMatchingAttrs().indexOf(
									ma.getIdentifier()); i++) {
								e.getMatchingKeys().add(i, "");
							}
						}

						// Check if there already is data at the matching
						// key index. This can occur in case of duplicate
						// attribute in an entity.
						String data = null;
						if (e.getMatchingKeys().size() > 0) {
							Integer index = getMatchingAttrs().indexOf(
									ma.getIdentifier());
							if (e.getMatchingKeys().size() < 2 || index < 2) {
								index = 0;
							} else {
								index = index - 1;
							}

							data = e.getMatchingKeys().get(index);

							if (data != null) {
								data = data + " " + ma.getData();
								e.getMatchingKeys().set(index, data);
							} else {
								data = ma.getData();
								e.getMatchingKeys().add(index, data);
							}
						} else {
							e.getMatchingKeys().add(ma.getData());
						}
					}

				}

				// clean the entity matching keys (to prevent blank index in
				// linked list
				if (e.getMatchingKeys().size() > 1) {
					LinkedList<String> normalizedMK = new LinkedList<String>();
					for (Iterator<String> iterator2 = e.getMatchingKeys()
							.iterator(); iterator2.hasNext();) {
						String emk = iterator2.next();
						if (emk != null) {
							normalizedMK.add(emk);
						}
					}
					e.getMatchingKeys().clear();
					e.setMatchingKeys(normalizedMK);
				}

				this.getData().add(e);
			}
		}

	}
}
