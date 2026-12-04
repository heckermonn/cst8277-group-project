/********************************************************************************************************
 * File:  NonChronicCare.java Course materials CST 8277
 *
 * @author Teddy Yap
 * @author Shariar (Shawn) Emami
 * 
 */
package com.algonquincollege.cst8277.entity;

import java.io.Serializable;

//TODO NCC01 - Add missing annotations, please see lecture slides.  Value 1 is chronic care and value 0 is non chronic care.
public class NonChronicCare extends SupportGroup implements Serializable {
	private static final long serialVersionUID = 1L;

	public NonChronicCare() {
		super(false);
	}
}