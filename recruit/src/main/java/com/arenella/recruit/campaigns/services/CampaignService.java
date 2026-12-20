package com.arenella.recruit.campaigns.services;

import java.security.Principal;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Set;
import java.util.UUID;

import com.arenella.recruit.campaigns.beans.Campaign;
import com.arenella.recruit.campaigns.beans.CampaignLogo;
import com.arenella.recruit.campaigns.beans.Candidate;
import com.arenella.recruit.campaigns.beans.Document;
import com.arenella.recruit.campaigns.beans.Document.DocumentType;
import com.arenella.recruit.campaigns.beans.IMNotification;
import com.arenella.recruit.campaigns.beans.Participation.ParticipantType;

import jakarta.transaction.Transactional;

/**
* Defines services for working with Campaigns 
*/
public interface CampaignService {

	/**
	* Returns any Campaign in which the User is a Participant
	* @param currentUserId - Id of the authenticated User
	* @return User's Campaigns
	*/
	Set<Campaign> fetchCampaignsForUser(String currentUserId);

	/**
	* Returns the Campaign based on the provided Id
	* @param campaignId 	- Id of the Campaign to return
	* @param currentUserId 	- Id of the authenticated User
	* @return Campaign
	*/
	Campaign fetchCampaignById(UUID campaignId, String currentUserId);

	/**
	* Adds a new Campaign
	* @param name			- Name of the Campaign
	* @param description	- Description of the Campaign
	* @param logo			- Logo		
	* @param currentUserId 	- Id of the authenticated User
	* @return
	*/
	void addCampaign(String name, String description, CampaignLogo logo, String currentUserId);

	/**
	* Adds a new Participation to an existing Campaign
	* @param contactId	 - Id of the Contact that will be participating in the Campaign
	* @param campaignId	 - Unique id of the Campaign
	* @param roleId		 - Unique id of the Role if provided
	* @param type		 - Type of participation the contact will have in the Campaign
	* @param currentUserId 	- Id of the authenticated User			
	*/
	void addParticipationToCampaign(String contactId, UUID campaignId, UUID roleId, ParticipantType type, String currentUserId);

	/**
	* Deletes an existing Participation from an existing Campaign
	* @param participationId -  Id of the Participation to delete
	* @param currentUserId 	 - Id of the authenticated User
	*/
	void deleteParticipation(UUID participationId, String currentUserId);

	/**
	* Adds a new Note to the Campaign
	* @param campaignId		- Id of the Campaign to add the Note to
	* @param roleId			- If Role level Note, the Id of the Role
	* @oaram candidateId	- If Candidate level, the Id of the Candidate
	* @param title			- If present the title of the Note
	* @param text			- Note text body
	* @param currentUserId 	- Id of the authenticated User
	*/
	void addNoteToCampaign(UUID campaignId, UUID roleId, String candidateId, String title, String text, String currentUserId);

	/**
	* Updates an existing Note
	* @param noteId			- Unique Identifier of the Note
	* @param title			- title for the Note
	* @param text			- Body text of the Note
	* @param currentUser 	- Id of the authenticated User
	*/
	void updateNote(UUID noteId, String title, String text, String currentUser);

	/**
	* Delete an existing Note
	* @param noteId 		- Id of the Note to delete
	* @param currentUserId 	- Id of the authenticated User
	*/
	void deleteNote(UUID noteId, String currentUserId);

	/**
	* Adds an Appointment to an existing Campaign
	* @param campaignId		- Id of the Campaign
	* @param roleId			- If the Appointment is at Role level the Id of the Role
	* @param name			- Name of the Appointment
	* @param description	- Description of the Appointment
	* @param phoneNumber	- Phone number to call for the Appointment if via Phone
	* @param videoLink		- Video link to use for the Appointment is via Video
	* @param when			- When the Appointment will take place
	* @param currentUser 	- Id of the authenticated User
	*/
	void addAppointment(UUID campaignId, UUID roleId, String name, String description, String phoneNumber, String videoLink, ZonedDateTime when, String currentUser);

	/**
	* Updates an existing appointment
	* @param appointmentId	- Id of the appointment to update
	* @param name			- name of the appointment
	* @param description	- Description of the Appointment
	* @param phoneNumber	- Phone number to call for the Appointment if via Phone
	* @param videoLink		- Video link to use for the Appointment is via Video
	* @param when			- When the Appointment will take place
	* @param currentUser 	- Id of the authenticated User
	*/
	void updateAppointment(UUID appointmentId, String name, String description, String phoneNumber, String videoLink, ZonedDateTime when, String currentUser);

	/**
	* Deletes an existing appointment
	* @param appointmentId 	- Id of the Appointment to delete
	* @param currentUser 	- Id of the authenticated User
	*/
	void deleteAppointment(UUID appointmentId, String currentUser);

	/**
	* Adds a Document to a Campaign
	* @param campaignId		- Id to associate the Document with
	* @param roleId			- If Role level document the Id of the Role to associate the Document with
	* @param candidateId	- If Candidate level document the Id of the Candidate to associate the Document with
	* @param title			- Title of the Document
	* @param type			- Type of the Document
	* @param bytes			- Bytes of the actual Document
	* @param currentUser	- Id of the authenticated User		
	*/
	void addDocument(UUID campaignId, UUID roleId, String candidateId, String title, DocumentType type, byte[] bytes, String currentUser);

	/**
	* Deletes the Document with the given Id
	* @param documentId 	- Id of the Document to delete
	* @param currentUser 	- Id of the authenticated User
	*/
	void deleteDocument(UUID documentId, String currentUser);

	/**
	* Adds a Role to an existing Campaign
	* @param campaignId		- Unique id of the Campaign to add the Role to
	* @param name			- Name of the Role
	* @param description	- Description of the Role
	* @param currentUser	- Id of the authenticated User
	 */
	void addRole(UUID campaignId, String name, String description, String currentUser);

	/**
	* Deletes a Campaign and all its Roles and associated objects
	* @param campaignId - Id of Campaign to Delete
	* @param currentUser	- Id of the authenticated User
	*/
	void deleteCampaign(UUID campaignId, String name);

	/**
	* Deletes a Role and all its Roles and associated objects
	* @param roleId 		- Id of Role to Delete
	* @param currentUser	- Id of the authenticated User
	*/
	void deleteRole(UUID roleId, String name);

	/**
	* Adds a Candidate to a Campaign/Role
	* @param campaignId		- Campaign to add Candidate to
	* @param roleId			- If Role level Role to add Candidate to
	* @param candidateId	- Id of Candidate to add to the Campaign / Role
	* @param currentUser	- Id of authenticated User
	*/
	void addCandidateToCampaign(UUID campaignId, UUID roleId, String candidateId, String currentUser);

	
	/**
	* Deletes a Candidate form a Campaign/Role
	* @param campaignId		- Campaign to delete the Candidate from
	* @param roleId			- If Role level Role to delete the Candidate from
	* @param candidateId	- Id of Candidate to remove from the Campaign / Role
	* @param currentUser	- Id of authenticated User
	*/
	void deleteCandidateFromCampaign(UUID campaignId, UUID roleId, String candidateId, String currentUser);

	/**
	* Returns Document matching documentID
	* @param documentId		- Document to retrieve
	* @param currentUser	- Id of authenticated Use
	*/
	Document fetchDocumentById(UUID documentId, String currentUser);

	/**
	* Adds an External Candidate to a Campaign or Role
	* @param campaignId - Id of Campaign to add Candidate to
	* @param roleId 	- Id of Role to add Candidate to
	* @param candidate	- Candidate Details
	* @param currentUser	- Id of authenticated User		
	*/
	void addExternalCandidateToCampaiginOrRole(UUID campaignId, UUID roleId, Candidate candidate, String currentUser);

	/**
	* Sends an external email message to specified external candidates. These are candidates that have no profile in 
	* the system but who have been added to a campaign by a recruiter for a campaigin or role
	* @param campaignId		- Id of the Campaign the message is associated with
	* @param roleId			- Id of the role ( optional ) the message is associated with
	* @param candidateIds	- Id's of external candidates to send message to
	* @param message		- Message to be sent
	* @param currentUser	- Id of authenticated user
	*/
	void messageExternalCampaignCandidates(UUID campaignId, UUID roleId, Set<String> candidateIds, String message, String currentUser);

	/**
	* Marks an External Candidates as either having rejected the request to add them to a Campaign/Role or not having responsed within the 
	* time frame. In either case the user details are anonymized and they are marked as deleted.
	* @param externalCandidateId - Id of the External Candidate
	*/
	@Transactional
	void rejectExternalCandidateConnectionRequest(UUID externalCandidateId);

	/**
	* Marks an External Candidate as having agreed to their details being added to the system
	* @param externalCandidateId - Id of the External Candidate
	*/
	void acceptExternalCandidateConnectionRequest(UUID externalCandidateId);

	/**
	* Returns whether or not the current user has access to Campaigin
	* features or not
	* @param currentUser - Id of authenticated User
	* @return Whether or not user has access to Campaign features
	*/
	boolean hasAccess(String currentUser);
	
	/**
	* Returns External Candidates that have missed the cuttoff for agreeing to have their details stored
	* in the Recruiters Campaign/Role
	* @param cuttOff - Date before which we consider an external candidate not to have replied
	* @return External Candidates who didn't respond to the request for authorization request in time
	*/
	public Set<Candidate> fetchExternalCandidatesThatMissedAuthorisationCuttoff(LocalDateTime cuttOff);
		
	/**
	* Retrieves candidates that need to be sent an email asking to extend the recruiters authorization to keep them 
	* in the system as an external Candidate for a specific Campaign/Role
	* @param cuttoff - Cut off for sending the email. Last email needs to be be before the cutt off and the last time permission was given must also be before the cutt off
	* @return Candidates requiring an email asking for extended authorization
	*/
	public Set<Candidate> fetchExternalCandidatesThatRequireAnnualRenewalAuthorizationEmail(LocalDateTime cuttoff);

	/**
	* Retrieves candidates that were sent and email asking to extend the authorization to retain them as an external Candidate
	* for a Campaign/Role but did not reply before the cuttoff
	* @param cuttoffRenewalEmail - 
	* @param cuttoff - If the candidates has provided permission after this cuttoff then they wont be included
	* @return Candidates requiring deletion because authroization was not given in time
	*/
	@Transactional
	public Set<Candidate> fetchExternalCandidatesThatMissedAuthorisationAnnualRenewalCuttoff(LocalDateTime cuttoffRenewalEmail, LocalDateTime cuttoff);

	/**
	* Sends an email asking the External candidate if their details for a specific Campaign/Role can be kept for another year
	* @param extCandidate - Details of External Candidate
	* @param campaign	  - Id of the Campaign the user is part of as an External Candidate
	* @param role	  	  - Id of the Role the user is part of as an External Candidate
	*/
	public void sendExternalCandiateDataRenentionRenewalMessageSendEmailCommand(Candidate candidate, UUID campaignId, UUID roleId);

	/**
	* Returns all Instant messaging notification where the current user is a Recruiter involved in the
	* Chat. 
	* @param currentUser - Currently authenticated User
	* @return All IM notification for IM chat's involving the current user
	*/
	public Set<IMNotification> fetchIMNotificationsForRecruiter(Principal currentUser);

	/**
	* Returns all the notification related to the Campaign or one of its Roles where the current recruiter 
	* is the Recruiter in the Chat
	* @param currentUser - Currently authenticated User
	* @param campaignId  - ID of Campaign Notification need to be related to
	* @return All IM notification for the Campaign and its Roles where the currentUser is part of the Chat the notification relates to
	*/
	public Set<IMNotification> fetchRecruitersIMNotificationsForCampaign(Principal currentUser, UUID campaignId);
	
	/**
	* Associated a Listing with a Campaign or Role 
	* @param listingId  	- Id of the Listing to be associated with a Campaigin or a ROle
	* @param campaignId 	- Id of the Campaign the Listing is associated with
	* @param roleId     	- If Role level the Id of the Role the listing is associated with
	* @param currentUser	- Id of authenticated user
	*/
	public void associateListingWithCampaign(UUID listingId, UUID campaignId, UUID roleId,String currentUser);
	
	/**
	* Remove the association of a Listing with a Campaign or Role 
	* @param campaignListingId  - Id of the association to be removed
	* @param campaignId 		- Id of the Campaign the Listing is associated with
	* @param roleId     		- If Role level the Id of the Role the listing is associated with
	* @param currentUser		- Id of authenticated user
	*/
	public void disassociateListingWithCampaign(UUID campaignListingId, UUID campaignId, UUID roleId, String currentUser);

	/**
	* Updates the Notes for a specific Candidate for a specific Campaign or Role
	* @param campaignId 	- Id of the Campaign the Candidate is associated with
	* @param roleId     	- If Role level the Id of the Role the Candidate is associated with
	* @param candidateId	- Id of the Candidate the Note belongs to
	* @param notes			- Notes relating to the Candidate
	* @param currentUser	- Id of authenticated User
	*/
	void updateCandidateNotes(UUID campaignId, UUID roleId, String candidateId, String notes, String currentUser);
	
} 