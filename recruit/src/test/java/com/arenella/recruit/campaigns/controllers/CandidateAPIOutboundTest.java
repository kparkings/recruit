package com.arenella.recruit.campaigns.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;

import org.junit.jupiter.api.Test;

import com.arenella.recruit.campaigns.beans.Candidate;
import com.arenella.recruit.campaigns.beans.Candidate.Type;
import com.arenella.recruit.campaigns.beans.CandidateGroup;
import com.arenella.recruit.campaigns.beans.CandidateGroup.Group;

/**
* Unit tests for the CandidateAPIOutbound class 
*/
class CandidateAPIOutboundTest {

	private static final String 	ID 						= "123";
	private static final Type 		TYPE 					= Type.INTERNAL;
	private static final String 	FIRST_NAME 				= "kevin";
	private static final String 	SURNAME 				= "parkings";
	private static final String 	COUNTRY_CODE 			= "it";
	private static final String 	JOB_TITLE 				= "Java Developer";
	private static final String 	EMAIL 					= "kparkings@gmail.com";
	private static final boolean 	DELETED_FROM_SYSTEM 	= false;
	private static final String		NOTES					= "some Notes";
	
	/**
	* Tests Construction based upon a Builder 
	*/
	@Test
	void testConstructor() {
		
		Candidate candidate = Candidate
				.builder()
					.id(ID)
					.type(TYPE)
					.firstName(FIRST_NAME)
					.surname(SURNAME)
					.countryCode(COUNTRY_CODE)
					.jobTitle(JOB_TITLE)
					.email(EMAIL)
					.deletedFromSystem(DELETED_FROM_SYSTEM)
					.notes(NOTES)
				.build();
		
		CandidateAPIOutbound outbound = CandidateAPIOutbound
				.builder()
					.from(candidate, Set.of(), false, Set.of())
				.build();
		
		assertEquals(ID, 					outbound.getId());
		assertEquals(TYPE, 					outbound.getType());
		assertEquals(FIRST_NAME, 			outbound.getFirstName());
		assertEquals(SURNAME, 				outbound.getSurname());
		assertEquals(COUNTRY_CODE, 			outbound.getCountryCode());
		assertEquals(JOB_TITLE, 			outbound.getJobTitle());
		assertEquals(EMAIL, 				outbound.getEmail());
		assertEquals(DELETED_FROM_SYSTEM, 	outbound.isDeletedFromSystem());
		assertEquals(Group.GROUP0, 			outbound.getGroup());
		assertEquals(NOTES, 				outbound.getNotes());
		
	}
	
	/**
	* Tests Construction based upon a Builder when the CandidateGroup is present
	*/
	@Test
	void testConstructorCandidateGroupProvided() {
		
		Candidate candidate = Candidate
				.builder()
					.id(ID)
					.type(TYPE)
					.firstName(FIRST_NAME)
					.surname(SURNAME)
					.countryCode(COUNTRY_CODE)
					.jobTitle(JOB_TITLE)
					.email(EMAIL)
					.notes(NOTES)
					.deletedFromSystem(DELETED_FROM_SYSTEM)
				.build();
		
		CandidateAPIOutbound outbound = CandidateAPIOutbound
				.builder()
					.from(candidate, Set.of(), false, Set.of(CandidateGroup.builder().candidateId(ID).group(Group.GROUP3).build()))
				.build();
		
		assertEquals(ID, 					outbound.getId());
		assertEquals(TYPE, 					outbound.getType());
		assertEquals(FIRST_NAME, 			outbound.getFirstName());
		assertEquals(SURNAME, 				outbound.getSurname());
		assertEquals(COUNTRY_CODE, 			outbound.getCountryCode());
		assertEquals(JOB_TITLE, 			outbound.getJobTitle());
		assertEquals(EMAIL, 				outbound.getEmail());
		assertEquals(DELETED_FROM_SYSTEM, 	outbound.isDeletedFromSystem());
		assertEquals(Group.GROUP3, 			outbound.getGroup());
		assertEquals(NOTES, 				outbound.getNotes());
		
	}
	
}