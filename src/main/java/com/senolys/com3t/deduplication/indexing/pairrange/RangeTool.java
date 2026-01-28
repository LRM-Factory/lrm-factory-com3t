package com.senolys.com3t.deduplication.indexing.pairrange;

import com.senolys.com3t.deduplication.indexing.bdm.BlockDistributionMatrix;

public class RangeTool {
	
	@SuppressWarnings("removal")
	public static Integer compute(Integer col, Integer row,
			Integer blockSize, Integer blockIndex, Double comptsPerReduceTask, BlockDistributionMatrix bdm) {

		double dcol = new Double(col);
		double dblockSize = new Double(blockSize);
		double drow = new Double(row);
		double cellIndex = 0.5 * dcol * (2.0 * dblockSize - dcol - 3.0) + drow
				- 1.0;
		double offset = pairIndexOffsetDouble(blockIndex, bdm);
		double pairIndex = cellIndex + offset;
		return (int) Math.floor(pairIndex / (comptsPerReduceTask));
	}

	@SuppressWarnings("removal")
	public static Double pairIndexOffsetDouble(Integer blockIndex, BlockDistributionMatrix bdm) {
		Double sum = 0.0;
		for (int i = 0; i <= blockIndex - 1; i++) {
			sum += new Double(bdm.size(i)) * (new Double(bdm.size(i) - 1.0));
		}
		return sum / 2;
	}

}
