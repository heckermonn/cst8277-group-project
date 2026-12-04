/********************************************************************************************************
 * File:  ChronicCare.java Course materials CST 8277
 *
 * @author Teddy Yap
 * @author Shariar (Shawn) Emami
 * 
 */
package com.algonquincollege.cst8277.entity;

import java.io.Serializable;

//TODO CC01 - Add missing annotations, please see lecture slides.  Value 1 is chronic care and value 0 is non chronic care.
public class ChronicCare extends SupportGroup implements Serializable {
	private static final long serialVersionUID = 1L;

	public ChronicCare() {
		super(true);
	}
}
