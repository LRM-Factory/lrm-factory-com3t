package com.senolys.com3t.input.analysis.core;

import java.util.Comparator;

public class StatisticsComparator implements Comparator<Statistics>{

	@Override
    public int compare(Statistics s1, Statistics s2) {
		String ss1 = s1.getTitle()+ s1.getName();
		String ss2 = s2.getTitle()+ s2.getName();
        return ss1.compareTo(ss2);
    }
}
