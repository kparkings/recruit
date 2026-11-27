package com.arenella.recruit.campaigns.services;

import java.util.Set;
import java.util.UUID;

import com.arenella.recruit.campaigns.beans.CampaignEmail;

/**
* Defines services for interacting with Campaign Email's 
*/
public interface CampaignEmailService {

	/**
	* Retrieves Email's relating to A given Campaign. This will also include
	* the email's for the child roles within the Campaign if no roleId is specified.
	* Where a roleId is specified only email's for the specified role will be returned
	* @param campaiginId 	- Id of the Campaign
	* @param roeId 			- Id of the Role if at Role level
	* @param loggedInUserId - Id of currently authenticated User
	* @return Email's for Campaign and its child Roles
	*/
	Set<CampaignEmail> fetchEmailsForCampaign(UUID campaiginId, UUID roleId, String loggedInUserId);
	
}
