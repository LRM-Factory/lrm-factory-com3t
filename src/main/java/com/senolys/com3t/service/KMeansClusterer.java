package com.senolys.com3t.service;

import lombok.Getter;
import org.apache.commons.math3.ml.clustering.CentroidCluster;
import org.apache.commons.math3.ml.clustering.Clusterable;
import org.apache.commons.math3.ml.clustering.KMeansPlusPlusClusterer;
import org.apache.commons.math3.util.Pair;

import java.util.ArrayList;
import java.util.List;

public class KMeansClusterer {

	public static List<List<String>> cluster(List<Pair<String, double[]>> stringPairs, int k) {
		List<IdVector> stringVectorPairs = new ArrayList<>();

		// Convert string pairs to vector pairs
		for (Pair<String, double[]> pair : stringPairs) {
			stringVectorPairs.add(new IdVector(pair.getFirst(), pair.getSecond()));
		}

		// Perform K-Means clustering
		KMeansPlusPlusClusterer<IdVector> kMeansClusterer = new KMeansPlusPlusClusterer<>(k, 1000);
		List<CentroidCluster<IdVector>> centroidClusters = kMeansClusterer.cluster(stringVectorPairs);


		return centroidsToClusters(centroidClusters);
	}

	private static List<List<String>> centroidsToClusters(List<CentroidCluster<IdVector>> centroidClusters){
		List<List<String>> clusters = new ArrayList<>();
		for (CentroidCluster<IdVector> centroidCluster : centroidClusters) {
			List<String> cluster = new ArrayList<>(centroidCluster.getPoints().stream().map(IdVector::id).toList());
			clusters.add(cluster);
		}
		return clusters;
	}


	record IdVector(String id, double[] vector) implements Clusterable {
		@Override
			public double[] getPoint() {
				return vector;
			}
		}
}
