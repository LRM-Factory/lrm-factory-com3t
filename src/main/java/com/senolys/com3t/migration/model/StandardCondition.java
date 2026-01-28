package com.senolys.com3t.migration.model;

import com.senolys.com3t.migration.model.condition.Condition;
import com.senolys.com3t.migration.model.condition.Exist;
import com.senolys.com3t.migration.model.operator.IfOp;

public class StandardCondition extends Condition{
	
	public StandardCondition(){
		
		super();
		this.setOperator(new IfOp());
		this.setTest(new Exist());
	}

}
