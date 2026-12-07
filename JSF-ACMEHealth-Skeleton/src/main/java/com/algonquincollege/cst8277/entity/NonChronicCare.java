/********************************************************************************************************
 * File:  NonChronicCare.java Course materials CST 8277
 *
 * @author Teddy Yap
 * @author Shariar (Shawn) Emami
 * 
 */
package com.algonquincollege.cst8277.entity;

import java.io.Serializable;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("0")
public class NonChronicCare extends SupportGroup implements Serializable {
	private static final long serialVersionUID = 1L;

	public NonChronicCare() {
		super(false);
	}
}