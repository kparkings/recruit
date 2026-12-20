package com.arenella.recruit.campaigns.controllers;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.Principal;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.arenella.recruit.campaigns.beans.Campaign;
import com.arenella.recruit.campaigns.beans.CampaignEmail;
import com.arenella.recruit.campaigns.beans.CampaignEmailAttachment;
import com.arenella.recruit.campaigns.beans.CampaignLogo;
import com.arenella.recruit.campaigns.beans.CampaignLogo.PHOTO_FORMAT;
import com.arenella.recruit.campaigns.beans.Candidate;
import com.arenella.recruit.campaigns.beans.CandidateGroup;
import com.arenella.recruit.campaigns.beans.Contact;
import com.arenella.recruit.campaigns.beans.Document;
import com.arenella.recruit.campaigns.beans.Document.DocumentType;
import com.arenella.recruit.campaigns.beans.IMNotification;
import com.arenella.recruit.campaigns.beans.Role;
import com.arenella.recruit.campaigns.services.CampaignContactService;
import com.arenella.recruit.campaigns.services.CampaignEmailService;
import com.arenella.recruit.campaigns.services.CampaignService;
import com.arenella.recruit.campaigns.services.CandidateGroupService;

/**
* Rest API for working with Campaign's 
*/
@RestController
public class CampaignController {
	
	public static final String MSG_EXTERNAL_CANDIDATE_REQ_REJECTION = "Thank you. The recruiter has been informed you do not wish them to store your details relating to this role and your imformation has been removed from the system.";
	public static final String MSG_EXTERNAL_CANDIDATE_REQ_ACCEPTANCE = "Thank you for your confirmation.";
	
	private final CampaignService 			campaignService;
	private final CampaignContactService 	contactService;
	private final CandidateGroupService		candidateGroupService;
	private final CampaignEmailService		campaignEmailService;
	
	/**
	* Constructor
	* @param campaignService 		- Services for interacting with Campaigin's
	* @param contactService  		- Services for interacting with Contact's
	* @param candidateGroupService 	- Services for interacting with CandidateGroup's
	*/
	public CampaignController(CampaignService campaignService, CampaignContactService contactService, CandidateGroupService	candidateGroupService, CampaignEmailService campaignEmailService) {
		this.campaignService 		= campaignService;
		this.contactService 		= contactService;
		this.candidateGroupService 	= candidateGroupService;
		this.campaignEmailService	= campaignEmailService;
	}
	
	/**
	* Returns a high level collection of Campaigns the authenticated user is a participant in
	* @param currentUser - Current authenticated user 
	* @return Campaigns the User is a participant in
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@GetMapping(path="campaign")
	public ResponseEntity<Set<CampaignOverviewAPIOutbound>> fetchCampaignsForUser(Principal currentUser) {
		
		Set<UUID> imNotificationCampaignIds = this.campaignService.fetchIMNotificationsForRecruiter(currentUser).stream().map(IMNotification::getCampaignId).collect(Collectors.toSet());
		
		LinkedHashSet<CampaignOverviewAPIOutbound> campaigns = this.campaignService.fetchCampaignsForUser(currentUser.getName())
				.stream()
				.map(c -> CampaignOverviewAPIOutbound.builder().from(c,imNotificationCampaignIds, this.campaignEmailService.fetchEmailsForCampaign(c.getId(), null, currentUser.getName())).build()).collect(Collectors.toCollection(LinkedHashSet::new));
		
		return new ResponseEntity<>(campaigns,  HttpStatus.OK);

	}
	
	
	//TOOD: [KP] Security issue. At present we are decorating all the Roles in the Campaign even if the User only has rights on a single Role.
	/**
	* Returns the Campaign requested Campaign
	* @param campaiginId - Unique Id of the Campaign to return
	* @param currentUser - Currently authenticated User
	* @return Campaign
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@GetMapping(path="campaign/{campaignId}")
	public ResponseEntity<CampaignAPIOutbound> fetchCampaign(@PathVariable("campaignId") UUID campaignId, Principal currentUser) {
		
		Campaign 		campaign 	= this.campaignService.fetchCampaignById(campaignId, currentUser.getName());
		Set<Contact> 	contacts 	= this.contactService.fetchContactsById(campaign.getParticipations().stream().map(p -> p.getContactId()).collect(Collectors.toSet()));
		
		Set<IMNotification> imNotifications = this.campaignService.fetchRecruitersIMNotificationsForCampaign(currentUser, campaignId);
		Set<CandidateGroup> candidateGroups = this.candidateGroupService.fetchCandidateGroupsForCampaign(campaignId);
		Set<CampaignEmail>  campaignEmails 	= this.campaignEmailService.fetchEmailsForCampaign(campaignId, null, currentUser.getName());
				
		return new ResponseEntity<>(CampaignAPIOutbound.builder().from(campaign, contacts, imNotifications, candidateGroups, campaignEmails).build(), HttpStatus.OK);
	}
	
	/**
	* Creates a new Campaign with the currentUser as the default admin
	* @param currentUser
	* @return ResponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@PostMapping(path="campaign",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<Void> addNewCampaign(@RequestPart("command") NewCampaignAPIInbound campaign, @RequestPart("logo") Optional<MultipartFile> logo, Principal currentUser) throws Exception{
		
		byte[] logoBytes = logo.isPresent()  ? logo.get().getBytes() : null;
		
		CampaignLogo logoX = Optional.of(logo).map(_ -> new CampaignLogo(logoBytes,PHOTO_FORMAT.jpeg)).orElse(null);
		
		this.campaignService.addCampaign(campaign.getName(), campaign.getDescription(), Optional.ofNullable(logoX).orElse(null), currentUser.getName());
		return new ResponseEntity<>(HttpStatus.CREATED);
	}
	
	/**
	* Deletes a Campaign and all its associated data
	* @param campaiginId - Id of Campaign to delete
	* @param currentUser - currently logged in User
	* @return ResponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@DeleteMapping(path="campaign/{campaignId}")
	public ResponseEntity<Void> deleteCampaign(@PathVariable("campaignId")UUID campaignId, Principal currentUser) {
		
		this.campaignService.deleteCampaign(campaignId, currentUser.getName());
		return new ResponseEntity<>(HttpStatus.OK);
	}
	
	/**
	* Adds a Role to an existing Campaign
	* @param campaignId - Id of the Campaign to add the Role to
	* @param command	- Details of the new Campaign
	* @return ResponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@PostMapping(path="campaign/{campaignId}/role")
	public ResponseEntity<Void> addRole(@PathVariable("campaignId") UUID campaignId, @RequestBody NewRoleAPIInbound command, Principal currentUser) {
		
		this.campaignService.addRole(campaignId, command.getName(), command.getDescription(), currentUser.getName());
		
		return new ResponseEntity<>(HttpStatus.CREATED);
	
	}	
	
	/**
	* Deletes a Role and all its associated data
	* @param roleId - Id of Role to delete
	* @param currentUser - currently logged in User
	* @return ResponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@DeleteMapping(path="campaign/{campaignId}/role/{roleId}")
	public ResponseEntity<Void> deleteRole(@PathVariable("campaignId")UUID campaignId, @PathVariable("roleId")UUID roleId, Principal currentUser) {
		
		this.campaignService.deleteRole(roleId, currentUser.getName());
		return new ResponseEntity<>(HttpStatus.OK);
	}
	
	/**
	* Adds a new Participation at either Campaign or Role level.
	* @param participation - Details of the new Participation
	* @param currentUser   - Currently authenticated User
	* @return ResponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@PostMapping(path="campaign/participant")
	public ResponseEntity<Void> addParticipation(@RequestBody AddParticipationAPIInbound participation, Principal currentUser){
		
		this.campaignService.addParticipationToCampaign(participation.getContactId(), participation.getCampaignId(), participation.getRoleId().orElse(null), participation.getType(), currentUser.getName());
		return new ResponseEntity<>(HttpStatus.OK);
	}
	
	/**
	* Deletes an existing Participation from a Campaign or Role
	* @param participationId - Id of Participation to 
	* @param currentUser     - Currently authenticated User
	* @return Builder
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@DeleteMapping(path="campaign/participant/{participationId}")
	public ResponseEntity<Void> deleteParticipation(@PathVariable("participationId") UUID participationId, Principal currentUser){
		this.campaignService.deleteParticipation(participationId, currentUser.getName());
		return new ResponseEntity<>(HttpStatus.OK);
	}
	
	/**
	* Adds an Appointment to the Campaign or Role level
	* @param appointment - Details of the Appointment
	* @param currentUser - Currently authenticated User
	* @return ResponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@PostMapping(path="campaign/appointment")
	public ResponseEntity<Void> addAppointment(@RequestBody AddAppointmentAPIInbound appointment, Principal currentUser){
		
		this.campaignService
			.addAppointment(
					appointment.getCampaignId(), 
					appointment.getRoleId().orElse(null), 
					appointment.getName(), 
					appointment.getDescription(), 
					appointment.getPhoneNumber().orElse(null),
					appointment.getVideoLink().orElse(null),
					appointment.getWhen(),
					currentUser.getName());
		
		return new ResponseEntity<>(HttpStatus.OK);
	
	}
	
	/**
	* Updates an existing Appointment
	* @param appointmentId 	- Id of the appointment to update
	* @param appointment   	- Details of the appointment
	* @param currentUser	- Currently authorized User
	* @return ResponeEntity
	 ù*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@PutMapping(path="campaign/appointment/{appointmentId}")
	public ResponseEntity<Void> updateAppointment(@PathVariable("appointmentId")UUID appointmentId, @RequestBody UpdateAppointmentAPIInbound appointment, Principal currentUser){
		this.campaignService.updateAppointment(appointmentId, appointment.getName(), appointment.getDescription(), appointment.getPhoneNumber().orElse(null), appointment.getVideoLink().orElse(null), appointment.getWhen(), currentUser.getName());
		return new ResponseEntity<>(HttpStatus.OK);
	}
	
	/**
	* Deletes an existing Appointment
	* @param appointmentId - Id of the Appointment to delete
	* @param currentUser   - Currently authenticated User
	* @return Builder
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@DeleteMapping(path="campaign/appointment/{appointmentId}")
	public ResponseEntity<Void> deleteAppointment(@PathVariable("appointmentId") UUID appointmentId, Principal currentUser){
		this.campaignService.deleteAppointment(appointmentId, currentUser.getName());
		return new ResponseEntity<>(HttpStatus.OK);
	}

	/**
	* Adds a new Document at the Campaign or Role level
	* @param document		- Contains document metadata
	* @param documentBytes	- bytes of the Actual document 	
	* @param principal		- Currently authenticated User
	* @return ResponseENtity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@PostMapping(path="campaign/document",consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
	public ResponseEntity<Void> addDocument(@RequestPart("document") AddDocumentAPIInbound document, @RequestPart("documentFile")MultipartFile documentFile, Principal principal) throws IOException{
		this.campaignService.addDocument(document.getCampaignId(), document.getRoleId().orElse(null), null, document.getTitle(), document.getType(), documentFile.getBytes(), principal.getName());
		return new ResponseEntity<>(HttpStatus.OK);	
	}
	
	/**
	* Deletes an existing Document
	* @param documentId		- Id of the Document to delete
	* @param currentUser	- Currently authenticated User
	* @return Builder
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@DeleteMapping(path="campaign/document/{documentId}")
	public ResponseEntity<Void> deleteDocument(@PathVariable("documentId") UUID documentId, Principal currentUser){
		this.campaignService.deleteDocument(documentId, currentUser.getName());
		return new ResponseEntity<>(HttpStatus.OK);	
	}
	
	/**
	* Adds a Candidate to a Campaign
	* @param campaignId		- Id of the Campaign to add the Candidate to
	* @param candidateId	- Id of the Candidate to add to the Campaign
	* @return ReponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@PutMapping(path="campaign/{campaignId}/candidate/{candidateId}")
	public ResponseEntity<Void> addCandidateToCampaign(@PathVariable("campaignId") UUID campaignId, @PathVariable("candidateId") String candidateId, Principal currentUser){
		this.campaignService.addCandidateToCampaign(campaignId, null, candidateId, currentUser.getName());
		return new ResponseEntity<>(HttpStatus.OK);	
	}
	
	/**
	* Adds a Candidate to a Role
	* @param campaignId		- Id of the Campaign to add the Candidate to
	* @param roleId			- Id of the Role to add the Candidate to
	* @param candidateId	- Id of the Candidate to add to the Campaign
	* @return ReponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@PutMapping(path="campaign/{campaignId}/role/{roleId}/candidate/{candidateId}")
	public ResponseEntity<Void> addCandidateToRole(@PathVariable("campaignId") UUID campaignId, @PathVariable("roleId") UUID roleId, @PathVariable("candidateId") String candidateId, Principal currentUser){
		this.campaignService.addCandidateToCampaign(campaignId, roleId, candidateId, currentUser.getName());
		return new ResponseEntity<>(HttpStatus.OK);	
	}
	
	/**
	* Deletes a Candidate from a Campaign
	* @param campaignId		- Id of the Campaign to add the Candidate to
	* @param candidateId	- Id of the Candidate to add to the Campaign
	* @return ReponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@DeleteMapping(path="campaign/{campaignId}/candidate/{candidateId}")
	public ResponseEntity<Void> deleteCandidateFromCampaign(@PathVariable("campaignId") UUID campaignId, @PathVariable("candidateId") String candidateId, Principal currentUser){
		this.campaignService.deleteCandidateFromCampaign(campaignId, null, candidateId, currentUser.getName());
		return new ResponseEntity<>(HttpStatus.OK);	
	}
	
	/**
	* Deletes a Candidate from a Role
	* @param campaignId		- Id of the Campaign to add the Candidate to
	* @param roleId			- Id of the Role to add the Candidate to
	* @param candidateId	- Id of the Candidate to add to the Campaign
	* @return ReponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@DeleteMapping(path="campaign/{campaignId}/role/{roleId}/candidate/{candidateId}")
	public ResponseEntity<Void> deleteCandidateFromRole(@PathVariable("campaignId") UUID campaignId, @PathVariable("roleId") UUID roleId, @PathVariable("candidateId") String candidateId, Principal currentUser){
		this.campaignService.deleteCandidateFromCampaign(campaignId, roleId, candidateId, currentUser.getName());
		return new ResponseEntity<>(HttpStatus.OK);	
	}
	
	/**
	* Returns the bytes of a Document
	* @param documentId - Id of the Document to retrieve
	* @param principal  - Currently authenticated User
	* @return bytes of Document
	* @throws Exception
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@GetMapping(value = "/campaign/document/{documentId}", produces = MediaType.APPLICATION_PDF_VALUE)
	public byte[] getDocumentAsPDF(@PathVariable("documentId")UUID documentId, Principal principal) throws Exception{
		
		Document 				document 		= this.campaignService.fetchDocumentById(documentId, principal.getName());
		byte[] 					fileBytes 		= null;
		ByteArrayOutputStream 	stream;
		
		fileBytes 	= document.getBytes();
		stream 		= new ByteArrayOutputStream(fileBytes.length);
		stream.write(fileBytes);
		
		return stream.toByteArray();
	}
	
	/**
	* Adds an External Candidate to a Campaign
	* @param campaignId 		- Id of Campaign to add the Candidate to
	* @param curriculumFile		- External candidates CV
	* @param externalCandidate 	- Contains details of the Candidate
	* @return
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@PostMapping(path="campaign/{campaignId}",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<Void> addExternalCandidateToCampaign(@PathVariable("campaignId")UUID campaignId, @RequestPart("externalCandidate") NewExternalCandidateAPIInbound externalCandidate, @RequestPart("documentFile") Optional<MultipartFile> curriculumFile, Principal principal) throws Exception{
		
		Candidate candidate = Candidate
				.builder()
				.firstName(externalCandidate.getFirstName())
				.surname(externalCandidate.getSurname())
				.email(externalCandidate.getEmail())
				.jobTitle(externalCandidate.getJobTitle())
				.countryCode(externalCandidate.getCountryCode())
				.id(UUID.randomUUID().toString())
				.build();
		
		this.campaignService.addExternalCandidateToCampaiginOrRole(campaignId, null, candidate, principal.getName());
		curriculumFile.ifPresent(_ -> {
			try {
				this.campaignService.addDocument(campaignId, null, candidate.getId(), "extcandidateCV", DocumentType.PDF, curriculumFile.get().getBytes(), principal.getName());
			}catch(Exception e) {
				throw new RuntimeException("Issue with file");
			}
		});
		
		return new ResponseEntity<>(HttpStatus.CREATED);	
	}
	
	/**
	* Adds an External Candidate to a Role
	* @param campaignId 		- Id of Campaign to add the Candidate to
	* @param roleId 			- Id of Role to add the Candidate to
	* @param curriculumFile		- External candidates CV
	* @param externalCandidate 	- Contains details of the Candidate
	* @return
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@PostMapping(path="campaign/{campaignId}/role/{roleId}",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<Void> addExternalCandidateToRole(@PathVariable("campaignId")UUID campaignId , @PathVariable("roleId") UUID roleId,@RequestPart("externalCandidate") NewExternalCandidateAPIInbound externalCandidate, @RequestPart("documentFile") Optional<MultipartFile> curriculumFile, Principal principal) throws Exception{
		
		Candidate candidate = Candidate
				.builder()
				.firstName(externalCandidate.getFirstName())
				.surname(externalCandidate.getSurname())
				.email(externalCandidate.getEmail())
				.jobTitle(externalCandidate.getJobTitle())
				.countryCode(externalCandidate.getCountryCode())
				.id(UUID.randomUUID().toString())
				.build();
		
		this.campaignService.addExternalCandidateToCampaiginOrRole(campaignId, roleId, candidate, principal.getName());
		
		curriculumFile.ifPresent(_ -> {
			try {
				this.campaignService.addDocument(campaignId, roleId, candidate.getId(), "extcandidateCV", DocumentType.PDF, curriculumFile.get().getBytes(), principal.getName());
			}catch(Exception e) {
				throw new RuntimeException("Issue with file");
			}
		});
		
		return new ResponseEntity<>(HttpStatus.CREATED);
	}
	
	/**
	* Sends message to selected external candidates
	* @param campaignId			- Id of Campaign message is associated with
	* @param messageDetails		- Details of message and recipients
	* @return ResponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@PostMapping(path="campaign/{campaignId}/externalMessage")
	public ResponseEntity<Void> messageExternalCandidatesForCampaigin(@PathVariable("campaignId")UUID campaignId, @RequestBody ExternaCandidatelMessageAPIInbound messageDetails, Principal principal){
		this.campaignService.messageExternalCampaignCandidates(campaignId, null, messageDetails.getCandidateIds(), messageDetails.getMessage(), principal.getName());
		return new ResponseEntity<>(HttpStatus.OK);
	}
	
	/**
	* Determines if User has access to the Campaign features
	* @param principal - currently logged in user
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') OR hasRole('RECRUITER')")
	@GetMapping(path="campaign/hasAccess", produces="application/json")
	public ResponseEntity<Boolean> hasChatAccess(Principal principal) {
		return ResponseEntity.ok(this.campaignService.hasAccess(principal.getName()));
	}
	
	/**
	* Sends message to selected external candidates
	* @param campaignId			- Id of Campaign message is associated with
	* @param roleId				- Id of the Role message is associated with
	* @param messageDetails		- Details of message and recipients
	* @return ResponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@PostMapping(path="campaign/{campaignId}/role/{roleId}/externalMessage")
	public ResponseEntity<Void> messageExternalCandidatesForRole(@PathVariable("campaignId")UUID campaignId , @PathVariable("roleId") UUID roleId, @RequestBody ExternaCandidatelMessageAPIInbound messageDetails, Principal principal){
		this.campaignService.messageExternalCampaignCandidates(campaignId, roleId, messageDetails.getCandidateIds(), messageDetails.getMessage(), principal.getName());
		return new ResponseEntity<>(HttpStatus.OK);
	}
	
	/**
	* Endpoint allows an external candidate to refuse their request to add them to a Campaign or Role
	* @param externalCandidateId - Id of the external candidate
	* @return Message informing external candidate their refusal was successful
	*/
	@GetMapping(path="/public/campaign/refuse-ecr/{externalCandidateId}")
	public ResponseEntity<String> refuseExternalCandidateConnectionReuqest(@PathVariable("externalCandidateId")UUID externalCandidateId){
		this.campaignService.rejectExternalCandidateConnectionRequest(externalCandidateId);
		return ResponseEntity.ok().body(MSG_EXTERNAL_CANDIDATE_REQ_REJECTION);
	}
	
	/**
	* Endpoint for an External Candidate to send agreement for their details to be stored
	* @param externalCandidateId - Id of external candidate being confirmed
	* @return Message informing external candidate their accpetance was successful
	*/
	@GetMapping(path="/public/campaign/accept-ecr/{externalCandidateId}")
	public ResponseEntity<String> acceptExternalCandidateConnectionReuqest(@PathVariable("externalCandidateId")UUID externalCandidateId){
		this.campaignService.acceptExternalCandidateConnectionRequest(externalCandidateId);
		return ResponseEntity.ok().body(MSG_EXTERNAL_CANDIDATE_REQ_ACCEPTANCE);
	}
	
	/**
	* Updates selected Campaign Candidates groups
	* @return ResponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@PutMapping(path="/campaign/{campaignId}/groups/")
	public ResponseEntity<Void> updateCampaignGroups(@RequestBody UpdateGroupAPIInbound updateGroupCommand, @PathVariable("campaignId")UUID campaignId, Principal principal) {
		
		updateGroupCommand.getCandidateIds().stream().forEach(candidateId -> {
			this.candidateGroupService.saveGandidateGroup(CandidateGroup.builder().candidateId(candidateId).campaignId(campaignId).group(updateGroupCommand.getGroup()).build(), principal.getName());
		});
		
		return ResponseEntity.ok().build(); 
	}
	
	/**
	* Updates selected Campaign Candidates groups
	* @return ResponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@PutMapping(path="/campaign/{campaignId}/role/{roleId}/groups/")
	public ResponseEntity<Void> updateRoleGroups(@RequestBody UpdateGroupAPIInbound updateGroupCommand, @PathVariable("campaignId")UUID campaignId, @PathVariable("roleId")UUID roelId, Principal principal) {
		
		updateGroupCommand.getCandidateIds().stream().forEach(candidateId -> {
			this.candidateGroupService.saveGandidateGroup(CandidateGroup.builder().candidateId(candidateId).campaignId(campaignId).roleId(roelId).group(updateGroupCommand.getGroup()).build(), principal.getName());
		});
		
		return ResponseEntity.ok().build(); 
	}
	
	/**
	* Associates a Listing with a Campaign
	* @return ResponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@PostMapping(path="/campaign/{campaignId}/listing/{listingId}")
	public ResponseEntity<Void> associateListingWithCampaign(@PathVariable("campaignId") UUID campaignId, @PathVariable("listingId") UUID listingId, Principal principal){
		this.campaignService.associateListingWithCampaign(listingId, campaignId, null, principal.getName());
		return ResponseEntity.ok().build(); 
	}
	
	/**
	* Associates a Listing with a Role
	* @return ResponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@PostMapping(path="/campaign/{campaignId}/role/{roleId}/listing/{listingId}")	
	public ResponseEntity<Void> associateListingWithRole(@PathVariable("campaignId") UUID campaignId, @PathVariable("roleId") UUID roleId, @PathVariable("listingId") UUID listingId, Principal principal){
		this.campaignService.associateListingWithCampaign(listingId, campaignId, roleId, principal.getName());
		return ResponseEntity.ok().build(); 
	}
	
	/**
	* Disassociates a Listing with a Campaign
	* @return ResponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@DeleteMapping(path="/campaign/{campaignId}/campaignlisting/{campaignListingId}")
	public ResponseEntity<Void> disassociateListingWithCampaign(@PathVariable("campaignId") UUID campaignId, @PathVariable("campaignListingId") UUID campaignListingId, Principal principal){
		this.campaignService.disassociateListingWithCampaign(campaignListingId, campaignId, null, principal.getName());
		return ResponseEntity.ok().build(); 
	}
	
	/**
	* Disassociates a Listing with a Role
	* @return ResponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@DeleteMapping(path="/campaign/{campaignId}/role/{roleId}/campaignlisting/{campaignListingId}")
	public ResponseEntity<Void> disassociateListingWithRole(@PathVariable("campaignId") UUID campaignId, @PathVariable("roleId") UUID roleId, @PathVariable("campaignListingId") UUID campaignListingId, Principal principal){
		this.campaignService.disassociateListingWithCampaign(campaignListingId, campaignId, null, principal.getName());
		return ResponseEntity.ok().build(); 
	}

	/**
	* Downloads Attachement for an email
	* @param campaignId - Id of the Campaign the email is associated with
	* @param emailId	- Id of the email
	* @param principal	- Auth
	* @return Attachment
	* @throws Exception
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@GetMapping(value="/campaign/{campaignId}/email/{emailId}/attachment/{attachmentId}")
	public ResponseEntity<ByteArrayResource> getCurriculum(@PathVariable("campaignId")UUID campaignId, @PathVariable("emailId")UUID emailId, @PathVariable("attachmentId")UUID attachmentId, Principal principal) throws Exception{
	
		Campaign 					campaign 	= this.campaignService.fetchCampaignById(campaignId, principal.getName());
		CampaignEmail 				email 		= this.campaignEmailService.fetchEmailsForCampaign(campaign.getId(), null, principal.getName()).stream().filter(e -> e.getId().equals(emailId)).findAny().orElseThrow(() -> new IllegalArgumentException("Unknown email"));
		HttpHeaders 				header 		= new HttpHeaders();
		CampaignEmailAttachment 	attachment 	= email.getAttachments().stream().filter(a -> a.getAttachmentId().equals(attachmentId)).findFirst().orElseThrow(() -> new IllegalArgumentException("Unknown Attechment"));
		ByteArrayOutputStream 		stream 		= new ByteArrayOutputStream(attachment.getFileBytes().length);
			
		stream.write(attachment.getFileBytes());
			
		header.setContentType(new MediaType("application", "force-download"));
		header.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=attachment." + attachment.getFileType());
		
		return new ResponseEntity<>(new ByteArrayResource(stream.toByteArray()), header, HttpStatus.OK);
		
	}
	
	/**
	* Downloads Attachment for an email
	* @param campaignId - Id of the Campaign the email is associated with
	* @param emailId	- Id of the email
	* @param principal	- Auth
	* @return Attachment
	* @throws Exception
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@GetMapping(value="/campaign/{campaignId}/role/{roleId}/email/{emailId}/attachment/{attachmentId}")
	public ResponseEntity<ByteArrayResource> getCurriculum(@PathVariable("campaignId")UUID campaignId, @PathVariable("roleId")UUID roleId, @PathVariable("emailId")UUID emailId, @PathVariable("attachmentId")UUID attachmentId, Principal principal) throws Exception{
	
		Campaign 					campaign 	= this.campaignService.fetchCampaignById(campaignId, principal.getName());
		Role 						role 		= campaign.getRoles().stream().filter(r -> r.getId().equals(roleId)).findAny().orElseThrow(() -> new IllegalArgumentException("Unknown Role"));
		CampaignEmail 				email 		= this.campaignEmailService.fetchEmailsForCampaign(campaignId, role.getId(), principal.getName()).stream().filter(e -> e.getId().equals(emailId)).findAny().orElseThrow(() -> new IllegalArgumentException("Unknown email"));
		HttpHeaders 				header 		= new HttpHeaders();
		CampaignEmailAttachment 	attachment 	= email.getAttachments().stream().filter(a -> a.getAttachmentId().equals(attachmentId)).findFirst().orElseThrow(() -> new IllegalArgumentException("Unknown Attechment"));
		ByteArrayOutputStream 		stream 		= new ByteArrayOutputStream(attachment.getFileBytes().length);
			
		stream.write(attachment.getFileBytes());
			
		header.setContentType(new MediaType("application", "force-download"));
		header.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=attachment." + attachment.getFileType());
		
		return new ResponseEntity<>(new ByteArrayResource(stream.toByteArray()), header, HttpStatus.OK);
		
	}
	
	/**
	* Marks a campaign email as having been read by at least one participant
	* @param campaignId - Id of Campaign the email belongs to
	* @param emailId    - Id of the email that has been read
	* @return ResponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@PutMapping(value="/campaign/{campaignId}/email/{emailId}/read")
	public ResponseEntity<Void> markCampaignEmailAsRead(@PathVariable("campaignId")UUID campaignId, @PathVariable("emailId")UUID emailId, Principal principal){
		this.campaignEmailService.markEmailAsRead(campaignId, null, emailId, principal.getName());
		return ResponseEntity.ok().build(); 
	}
	
	/**
	* Marks a campaign email as having been read by at least one participant
	* @param campaignId - Id of Campaign the email belongs to
	* @param roleId 	- Id of Role the email belongs to
	* @param emailId    - Id of the email that has been read
	* @return ResponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@PutMapping(value="/campaign/{campaignId}/role/{roleId}/email/{emailId}/read")
	public ResponseEntity<Void> markCampaignRoleEmailAsRead(@PathVariable("campaignId")UUID campaignId, @PathVariable("roleId")UUID roleId, @PathVariable("emailId")UUID emailId, Principal principal){
		this.campaignEmailService.markEmailAsRead(campaignId, roleId, emailId, principal.getName());
		return ResponseEntity.ok().build(); 
	}
	
	
	
	
	
	
	//TOTO: [KP] 2. When candidate is deleted we need to delete its note
	//TODO: [KP] 3. In FE We need Candidate to have not with an Id.
	//TODO: [KP] 4. Need to remove Documents from full Campaign
	//TODO: [KP] 5. Need endpoint to retrieve documents
	//TODO: [KP] 6. Need to associate Documents at candidate level so we can add a CV for an external candidate ( BE = Genric document solution FE = CV (document) )
	
	
	
	
	
	/**
	* Adds a Note to the Campaign or Role level
	* @param note			- Details of the Note
	* @param currentUser	- Currently authenticated User
	* @return ResponseEntity
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@PostMapping(path="campaign/note")
	public ResponseEntity<Void> addNote(@RequestBody AddNoteAPIInbound note, Principal currentUser){
		this.campaignService.addNoteToCampaign(note.getCampaignId(), note.getRoleId().orElse(null), null, note.getTitle().orElse(null), note.getText(), currentUser.getName());
		return new ResponseEntity<>(HttpStatus.OK);
	}
	
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@PutMapping(path="campaign/note/{noteId}")
	public ResponseEntity<Void> updateNote(@PathVariable("noteId")UUID noteId, @RequestBody UpdateNoteAPIInbound note, Principal currentUser){
		this.campaignService.updateNote(noteId, note.getTitle().orElse(null), note.getText(), currentUser.getName());
		return new ResponseEntity<>(HttpStatus.OK);
	}
	
	/**
	* Deletes an existing Note
	* @param noteId			- Id of the Note to delete
	* @param currentUser	- Currently authenticated User
	* @return
	*/
	@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	@DeleteMapping(path="campaign/note/{noteId}")
	public ResponseEntity<Void> deleteNote(@PathVariable("noteId") UUID noteId, Principal currentUser){
		this.campaignService.deleteNote(noteId, currentUser.getName());
		return new ResponseEntity<>(HttpStatus.OK);
	}
	
	
	
	/**
	* Updates selected Campaign Candidates notes
	* @return ResponseEntity
	*/
	//@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	//@PutMapping(path="/campaign/{campaignId}/candidate/{candidateId}/notes/")
	//public ResponseEntity<Void> updateCampaignCandidateNotes(@RequestBody UpdateCandidateNotesAPIInbound command, @PathVariable("campaignId")UUID campaignId, @PathVariable("candidateId")String candidateId,Principal principal) {
		
	//	this.campaignService.updateCandidateNotes(campaignId, null, candidateIdm command.getNotes(), principal.getName());
		
	//	return ResponseEntity.ok().build(); 
	//}
	
	/**
	* Updates selected Campaign Candidates notes
	* @return ResponseEntity
	*/
	//@PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_RECRUITER')")
	//@PutMapping(path="/campaign/{campaignId}/role/{roleId}/candidate/{candidateId}/notes/")
	//public ResponseEntity<Void> updateRoleCandidateNotes(@RequestBody UpdateCandidateNotesAPIInbound command, @PathVariable("campaignId")UUID campaignId, @PathVariable("roleId")UUID roleId, @PathVariable("candidateId")String candidateId, Principal principal) {
		
	//	this.campaignService.updateCandidateNotes(campaignId, roleId, candidateId, command.getNotes(), principal.getName());
			
	//	return ResponseEntity.ok().build(); 
	//}
	
}