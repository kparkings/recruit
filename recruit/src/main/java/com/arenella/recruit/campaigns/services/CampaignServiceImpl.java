package com.arenella.recruit.campaigns.services;

import java.security.Principal;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.arenella.recruit.campaign.dao.AppointmentEntityDao;
import com.arenella.recruit.campaign.dao.CampaignDao;
import com.arenella.recruit.campaign.dao.CampaignIMNotificationDao;
import com.arenella.recruit.campaign.dao.CampaignListingDao;
import com.arenella.recruit.campaign.dao.CampaignListingRegistrationDao;
import com.arenella.recruit.campaign.dao.CandidateEntityDao;
import com.arenella.recruit.campaign.dao.CandidateGroupEntityDao;
import com.arenella.recruit.campaign.dao.ContactEntityDao;
import com.arenella.recruit.campaign.dao.DocumentEntityDao;
import com.arenella.recruit.campaign.dao.NoteEntityDao;
import com.arenella.recruit.campaign.dao.ParticipationEntityDao;
import com.arenella.recruit.campaign.dao.RoleDao;
import com.arenella.recruit.campaigns.adapters.CampaignExternalEventPublisher;
import com.arenella.recruit.campaigns.adapters.ExternalCandiateAddedToSystemSendEmailCommand;
import com.arenella.recruit.campaigns.adapters.ExternalCandiateDataRetentionRenewalSendEmailCommand;
import com.arenella.recruit.campaigns.adapters.ExternalCandiateMessageSendEmailCommand;
import com.arenella.recruit.campaigns.beans.Appointment;
import com.arenella.recruit.campaigns.beans.Campaign;
import com.arenella.recruit.campaigns.beans.CampaignListing;
import com.arenella.recruit.campaigns.beans.CampaignListingRegistration;
import com.arenella.recruit.campaigns.beans.CampaignLogo;
import com.arenella.recruit.campaigns.beans.Candidate;
import com.arenella.recruit.campaigns.beans.CandidateGroup;
import com.arenella.recruit.campaigns.beans.CandidateGroup.Group;
import com.arenella.recruit.campaigns.beans.Contact;
import com.arenella.recruit.campaigns.beans.Contact.SubscriptionType;
import com.arenella.recruit.campaigns.beans.Document;
import com.arenella.recruit.campaigns.beans.Participation;
import com.arenella.recruit.campaigns.beans.Document.DocumentType;
import com.arenella.recruit.campaigns.beans.IMNotification;
import com.arenella.recruit.campaigns.beans.Note;
import com.arenella.recruit.campaigns.beans.Participation.ParticipantType;
import com.arenella.recruit.campaigns.beans.Role;
import com.arenella.recruit.emailservice.beans.Email.EmailRecipient;
import com.arenella.recruit.emailservice.beans.Email.EmailRecipient.ContactType;

import jakarta.transaction.Transactional;

import com.arenella.recruit.campaigns.beans.Candidate.Type;

/**
* Services for working with Campaigns 
*/
@Service
public class CampaignServiceImpl implements CampaignService{

	public static final String ERR_MSG_USER_NOT_PARTICIPANT 				= "You are not a participant in the Campaign.";
	public static final String ERR_MSG_CAMPAIGN_NOT_FOUND 					= "Unknown Campaign.";
	public static final String ERR_MSG_UNKNOWN_CANDIDATE					= "Unknown Candidate.";
	public static final String ERR_MSG_CONTACT_ALREADY_PARTICIPANT 			= "Cannot add existing participant.";
	public static final String ERR_MSG_NO_ADMIN_ROLE_FOR_USER				= "Only Admin Users can perform this action.";
	public static final String ERR_MSG_UNKNOWN_PARTICIPATION				= "Unknown Participation.";
	public static final String ERR_MSG_UNKNOWN_NOTE 						= "Cannot retrieve unknown Note.";
	public static final String ERR_MSG_UNKNOWN_APPOINTMENT 					= "Cannot retrieve unknown Appointment.";
	public static final String ERR_MSG_UNKNOWN_DOCUMENT 					= "Cannot retrieve unknown Document.";
	public static final String ERR_MSG_UNSUPPORTED_DOC_TYPE 				= "Document type not supported.";
	public static final String ERR_MSG_UNASSOCIATED_CANDIDATE_CAMPAIGN 		= "Cant send message to External User not associated with the Campaign";
	public static final String ERR_MSG_UNASSOCIATED_CANDIDATE_ROLE	 		= "Cant send message to External User not associated with the Role";
	public static final String UNKNOWN_LISTING 								= "Unknown Listing";
	public static final String NOT_OWNER_LISTING 							= "User is not owner of Listing";
	public static final String ERR_MSG_CANDIDATE_NOT_PRESENT				= "Candidate does not exist at this location";
	
	
	private final CampaignDao 						campaignDao;
	private final ContactEntityDao 					contactDao;
	private final ParticipationEntityDao 			participationDao;
	private final NoteEntityDao						noteDao;
	private final AppointmentEntityDao				appointmentDao;
	private final DocumentEntityDao					documentDao;
	private final CampaignFileSecurityParser		fileSecurityParser;
	private final RoleDao							roleDao;
	private final CandidateEntityDao				candidateDao;
	private final CampaignExternalEventPublisher 	eventPublisher;
	private final CampaignIMNotificationDao 		imNotificationDao;
	private final CandidateGroupEntityDao			candidateGroupDao;
	private final CampaignListingDao				campaignListingDao;
	private final CampaignListingRegistrationDao	campaignListingRegistrationDao;
	private final CampaignAuthUtility				campaignAuthUtil;
	
	/**
	* Constructor
	* @param campaignDao					- For working with Campaigns
	* @param contactDao						- For working with Contacts
	* @param participationDao				- For working with Paricipation's
	* @param appointmentDao					- For working with Appointments
	* @param documentDao					- For working with Documents
	* @param fileSecurityParser				- To check file is of type specified
	* @param roleDao						- For working with Roles
	* @param candidateDao					- For working with Candidates
	* @param eventPublisher					- For publishing events/commands to external services
	* @param imNotificationDao				- For working with IM Noficiation's relating to the Campaign
	* @param candidateGroupDao				- For working with CandidateGroups
	* @param campaignListingRegistrationDao - For working with Job board Listing registrations
	*/
	public CampaignServiceImpl(
			CampaignDao 					campaignDao, 
			ContactEntityDao 				contactDao, 
			ParticipationEntityDao 			participationDao, 
			NoteEntityDao 					noteDao, 
			AppointmentEntityDao 			appointmentDao,
			DocumentEntityDao				documentDao,
			CampaignFileSecurityParser		fileSecurityParser,
			RoleDao							roleDao,
			CandidateEntityDao				candidateDao,
			CampaignExternalEventPublisher 	eventPublisher,
			CampaignIMNotificationDao		imNotificationDao,
			CandidateGroupEntityDao			candidateGroupDao,
			CampaignListingDao				campaignListingDao,
			CampaignListingRegistrationDao	campaignListingRegistrationDao,
			CampaignAuthUtility				campaignAuthUtil) {
		this.campaignDao 						= campaignDao;
		this.contactDao 						= contactDao;
		this.participationDao 					= participationDao;
		this.noteDao 							= noteDao;
		this.appointmentDao						= appointmentDao;
		this.documentDao  						= documentDao;
		this.fileSecurityParser 				= fileSecurityParser;
		this.roleDao							= roleDao;
		this.candidateDao						= candidateDao;
		this.eventPublisher						= eventPublisher;
		this.imNotificationDao  				= imNotificationDao;
		this.candidateGroupDao 					= candidateGroupDao;
		this.campaignListingDao 				= campaignListingDao;
		this.campaignListingRegistrationDao 	= campaignListingRegistrationDao;
		this.campaignAuthUtil					= campaignAuthUtil;
	}
	
	/**
	* Refer to the CampaignService interface for details 
	*/
	@Override
	public Set<Campaign> fetchCampaignsForUser(String currentUserId) {
		return this.campaignDao.fetchCampaignsForUser(currentUserId);
	}

	/**
	* Refer to the CampaignService interface for details 
	*/
	@Override
	public Campaign fetchCampaignById(UUID campaignId, String currentUserId) {
		
		Campaign campaign = this.campaignDao.fetchCampaignReadOnly(campaignId).orElseThrow(() -> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		
		campaign.getParticipations().stream().filter(p -> p.getContactId().equals(currentUserId)).findAny().orElseThrow(() -> new IllegalArgumentException(ERR_MSG_USER_NOT_PARTICIPANT));
		
		Set<Role> rolesUserHasAccessTo = campaign.getRoles()
				.stream()
				.filter(r -> r.getParticipations().stream().filter(p -> p.getContactId().equals(currentUserId)).findAny().isPresent()).collect(Collectors.toSet());
		
		return Campaign.builder().from(campaign).roles(rolesUserHasAccessTo).build();
	}
	
	/**
	* Refer to the CampaignService interface for details 
	*/
	@Override
	public void addCampaign(String name, String description, CampaignLogo logo, String currentUserId) {
		
		UUID 	campaignId 	= UUID.randomUUID();
		
		campaignAuthUtil.fetchAndValidateContactForCurrentUser(currentUserId);
		
		Campaign campaign = Campaign
				.builder()
					.created(LocalDateTime.now())
					.description(description)
					.id(campaignId)
					.logo(logo)
					.name(name)
					.participation(Participation
							.builder()
								.campaignId(campaignId)
								.contactId(currentUserId)
								.participationId(UUID.randomUUID())
								.type(Participation.ParticipantType.ADMIN)
							.build())
				.build();
		
		this.campaignDao.saveCampaign(campaign);
	}

	/**
	* Refer to the CampaignService interface for details 
	*/
	@Override
	public void addParticipationToCampaign(String contactId, UUID campaignId, UUID roleId, ParticipantType type, String currentUserId) {
		
		this.campaignAuthUtil.fetchAndValidateContactForCurrentUser(currentUserId);
		
		Campaign campaign = this.campaignDao.fetchCampaign(campaignId).orElseThrow(() -> new IllegalArgumentException(ERR_MSG_CAMPAIGN_NOT_FOUND));
		
		this.campaignAuthUtil.fetchContactFor(contactId);
		
		AtomicBoolean isAdminAtRoleLevel = new AtomicBoolean(false);
		
		Optional.ofNullable(roleId).ifPresent(rId -> 
			campaign.getRoles().stream().filter(r -> r.getId() == rId).findAny().ifPresent(role -> 
				role.getParticipations().stream().filter(p -> p.getType() == ParticipantType.ADMIN && p.getContactId().equals(currentUserId)).findAny().ifPresent(_ -> 
					isAdminAtRoleLevel.set(true)
				)
			)
		);
		
		if (!isAdminAtRoleLevel.get()) {
			campaign.getParticipations()
				.stream()
				.filter(p -> p.getContactId().equals(currentUserId) && p.getType() == ParticipantType.ADMIN)
				.findAny().orElseThrow(() -> new RuntimeException(ERR_MSG_NO_ADMIN_ROLE_FOR_USER));
		}
		
		Optional.ofNullable(roleId).ifPresent(rId -> 
			campaign.getRoles().stream().filter(r -> r.getId() == rId).findAny().ifPresent(role -> 
				role.getParticipations().stream().filter(p -> p.getContactId().equals(contactId)).findAny().ifPresent(_ -> {
					throw new IllegalArgumentException(ERR_MSG_CONTACT_ALREADY_PARTICIPANT);
				})
			)
		);
		
		if (Optional.ofNullable(roleId).isEmpty()) {
			campaign.getParticipations().stream().filter(p -> p.getContactId().equals(contactId) && p.getRoleId().isEmpty()).findAny().ifPresent(_ -> {
				throw new IllegalArgumentException(ERR_MSG_CONTACT_ALREADY_PARTICIPANT);
			});
		} else {
			campaign.getParticipations().stream().filter(p -> p.getContactId().equals(contactId) && p.getRoleId().isPresent() && p.getRoleId().get().equals(roleId)).findAny().ifPresent(_ -> {
				throw new IllegalArgumentException(ERR_MSG_CONTACT_ALREADY_PARTICIPANT);
			});
		}
		
		this.participationDao.saveParticipation(Participation
						.builder()
							.participationId(UUID.randomUUID())
							.campaignId(campaignId)
							.contactId(contactId)
							.roleId(roleId)
							.type(type)
						.build());
		
	}

	/**
	* Refer to the CampaignService interface for details 
	*/
	@Override
	public void deleteParticipation(UUID participationId, String currentUserId) {
	
		this.campaignAuthUtil.fetchAndValidateContactForCurrentUser(currentUserId);
		
		Participation 	participation 	= this.participationDao.fetchParticipationById(participationId).orElseThrow(()-> new IllegalArgumentException(ERR_MSG_UNKNOWN_PARTICIPATION));
		Campaign 		campaign 		= this.campaignDao.fetchCampaign(participation.getCampaignId()).orElseThrow(()-> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		
		this.campaignAuthUtil.checkLoggedInUserIsAdminForParticipation(campaign, participation, currentUserId);
		this.campaignAuthUtil.checkAtLeastOneAdminUserLeftAfterAction(campaign, participation);
		
		if (participation.getRoleId().isEmpty()) {
			campaign = Campaign
				.builder()
				.from(campaign)
				.participants(campaign.getParticipations().stream().filter(p -> !p.getParticipationId().equals(participationId)).collect(Collectors.toSet()))
				.build();
			
			this.campaignDao.saveCampaign(campaign);
			
		} else {
			
			Role role = this.roleDao.fetchRoleById(participation.getRoleId().get()).get();
			
			role = Role.builder().from(role).participants(role.getParticipations().stream().filter(p -> !p.getParticipationId().equals(participationId)).collect(Collectors.toSet())).build();
			
			this.roleDao.saveRole(role, campaign.getId());
			
		}
	
	}
	
	/**
	* Refer to the CampaignService interface for details 
	*/
	@Override
	public void addNoteToCampaign(UUID campaignId, UUID roleId, String candidateId, String title, String text, String currentUserId) {
		
		Campaign campaign = this.campaignDao.fetchCampaign(campaignId).orElseThrow(()-> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		
		this.campaignAuthUtil.fetchAndValidateContactForCurrentUser(currentUserId);
		this.campaignAuthUtil.checkLoggedInUserIsAdminOrEditForCampaignOrRole(campaign, roleId, currentUserId);
	
		Optional.ofNullable(candidateId).ifPresent(_ -> {
		
			Optional.ofNullable(roleId).ifPresent(r -> {
				campaign.getRoles().stream().filter(role -> role.getId().equals(r)).findAny().ifPresent(role -> {
					if (role.getCandidates().stream().filter(candidate -> candidate.getId().equals(candidateId)).findAny().isEmpty()) {
						throw new IllegalArgumentException(ERR_MSG_CANDIDATE_NOT_PRESENT);
					}
				});
			});
			
			if (Optional.ofNullable(roleId).isEmpty() && campaign.getCandidates().stream().filter(candidate -> candidate.getId().equals(candidateId)).findAny().isEmpty()) {
				throw new IllegalArgumentException(ERR_MSG_CANDIDATE_NOT_PRESENT);
			}
			
		});
		
		this.campaignDao.saveCampaign(Campaign
				.builder()
				.from(campaign)
				.note(Note
						.builder()
							.campaignId(campaignId)
							.created(LocalDateTime.now())
							.id(UUID.randomUUID())
							.roleId(roleId)
							.candidateId(candidateId)
							.text(text)
							.title(title)
						.build())
				.build());
		
	}

	/**
	* Refer to the CampaignService interface for details 
	*/
	@Override
	public void updateNote(UUID noteId, String title, String text, String currentUserId) {
		
		this.campaignAuthUtil.fetchAndValidateContactForCurrentUser(currentUserId);
		
		Note 		note 		= this.noteDao.fetchNoteById(noteId).orElseThrow(() -> new IllegalArgumentException(ERR_MSG_UNKNOWN_NOTE));
		Campaign 	campaign 	= this.campaignDao.fetchCampaign(note.getCampaignId()).orElseThrow(() -> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		
		this.campaignAuthUtil.checkLoggedInUserIsAdminOrEditForCampaignOrRole(campaign, note.getRoleId().orElse(null), currentUserId);
		
		this.campaignDao.saveCampaign(Campaign
				.builder()
					.from(campaign)
					.notes(campaign.getNotes().stream().filter(n -> n.getId() != noteId).collect(Collectors.toSet()))
					.note(Note
							.builder()
								.from(note)
								.title(title)
								.text(text)
							.build())
				.build());
		
	}
	
	/**
	* Refer to the CampaignService interface for details 
	*/
	@Override
	public void deleteNote(UUID noteId, String currentUserId) {
		
		this.campaignAuthUtil.fetchAndValidateContactForCurrentUser(currentUserId);
		
		Note 		note 		= this.noteDao.fetchNoteById(noteId).orElseThrow(() -> new IllegalArgumentException(ERR_MSG_UNKNOWN_NOTE));
		Campaign 	campaign 	= this.campaignDao.fetchCampaign(note.getCampaignId()).orElseThrow(() -> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		
		this.campaignAuthUtil.checkLoggedInUserIsAdminOrEditForCampaignOrRole(campaign, note.getRoleId().orElse(null), currentUserId);
		
		if (note.getRoleId().isPresent()) {
			note.getRoleId().ifPresent(roleId -> {
				
				Role role = this.roleDao.fetchRoleById(roleId).get();
				
				role = Role.builder().from(role).notes(role.getNotes().stream().filter(n -> !n.getId().equals(noteId)).collect(Collectors.toSet())).build();
				
				this.roleDao.saveRole(role, campaign.getId());
				
			});
		} else {
			this.campaignDao.saveCampaign(Campaign
				.builder()
					.from(campaign)
					.notes(campaign.getNotes().stream().filter(n -> n.getId() != noteId).collect(Collectors.toSet()))
				.build());
		}
		
	}

	/**
	* Refer to the CampaignService interface for details 
	*/
	@Override
	public void addAppointment(UUID campaignId, UUID roleId, String name, String description, String phoneNumber, String videoLink, ZonedDateTime when, String currentUserId) {
	
		this.campaignAuthUtil.fetchAndValidateContactForCurrentUser(currentUserId);
		
		Campaign 	campaign 	= this.campaignDao.fetchCampaign(campaignId).orElseThrow(() -> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
	
		this.campaignAuthUtil.checkLoggedInUserIsAdminOrEditForCampaignOrRole(campaign, roleId, currentUserId);
		
		Appointment appointment = Appointment
				.builder()
					.campaignId(campaignId)
					.appointmentId(UUID.randomUUID())
					.description(description)
					.name(name)
					.phoneNumber(phoneNumber)
					.roleId(roleId)
					.videoLink(videoLink)
					.when(when)
				.build();
		
		this.campaignDao.saveCampaign(Campaign
				.builder()
					.from(campaign)
					.appointment(appointment)
				.build());
		
	}

	/**
	* Refer to the CampaignService interface for details 
	*/
	@Override
	public void updateAppointment(UUID appointmentId, String name, String description, String phoneNumber, String videoLink, ZonedDateTime when, String currentUserId) {
		
		this.campaignAuthUtil.fetchAndValidateContactForCurrentUser(currentUserId);
		
		Appointment appointment = this.appointmentDao.fetchAppointmentById(appointmentId).orElseThrow(() 	 -> new IllegalArgumentException(ERR_MSG_UNKNOWN_APPOINTMENT));
		Campaign 	campaign 	= this.campaignDao.fetchCampaign(appointment.getCampaignId()).orElseThrow(() -> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		
		this.campaignAuthUtil.checkLoggedInUserIsAdminOrEditForCampaignOrRole(campaign, appointment.getRoleId().orElse(null), currentUserId);
		
		Appointment updatedAppointment = Appointment
				.builder()
					.from(appointment)
					.description(description)
					.name(name)
					.phoneNumber(phoneNumber)
					.roleId(appointment.getRoleId().orElse(null))
					.videoLink(videoLink)
					.when(when)
				.build();
		
		this.campaignDao.saveCampaign(Campaign
				.builder()
					.from(campaign)
					.appointments(campaign.getAppointments().stream().filter(a -> a.getAppointmentId() != appointmentId).collect(Collectors.toSet()))
					.appointment(updatedAppointment)
				.build());
	}

	/**
	* Refer to the CampaignService interface for details 
	*/
	@Override
	public void deleteAppointment(UUID appointmentId, String currentUserId) {
		
		this.campaignAuthUtil.fetchAndValidateContactForCurrentUser(currentUserId);
		
		Appointment appointment = this.appointmentDao.fetchAppointmentById(appointmentId).orElseThrow(() 	 -> new IllegalArgumentException(ERR_MSG_UNKNOWN_APPOINTMENT));
		Campaign 	campaign 	= this.campaignDao.fetchCampaign(appointment.getCampaignId()).orElseThrow(() -> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		
		this.campaignAuthUtil.checkLoggedInUserIsAdminOrEditForCampaignOrRole(campaign, appointment.getRoleId().orElse(null), currentUserId);
		
		this.appointmentDao.deleteById(appointmentId);
		
	}

	/**
	* Refer to the CampaignService interface for details 
	*/
	@Override
	public void addDocument(UUID campaignId, UUID roleId,String candidateId, String title, DocumentType type, byte[] bytes, String currentUserId) {	
		
		this.campaignAuthUtil.fetchAndValidateContactForCurrentUser(currentUserId);
		
		Campaign campaign = this.campaignDao.fetchCampaign(campaignId).orElseThrow(() -> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		
		this.campaignAuthUtil.checkLoggedInUserIsAdminOrEditForCampaignOrRole(campaign, roleId, currentUserId);
		
		if (!this.fileSecurityParser.isSafe(bytes)) {		
			throw new IllegalArgumentException(ERR_MSG_UNSUPPORTED_DOC_TYPE);
		}
		
		this.documentDao.saveDocument(Document
				.builder()
					.bytes(bytes)
					.campaignId(campaignId)
					.created(LocalDateTime.now())
					.documentId(UUID.randomUUID())
					.roleId(roleId)
					.candidateId(candidateId)
					.title(title)
					.type(type)
				.build());
		
	}
	
	/**
	* Refer to the CampaignService interface for details 
	*/
	@Override
	public void deleteDocument(UUID documentId, String currentUserId) {
		
		this.campaignAuthUtil.fetchAndValidateContactForCurrentUser(currentUserId);
		
		Document document = this.documentDao.fetchDocumentById(documentId).orElseThrow(() -> new IllegalArgumentException(ERR_MSG_UNKNOWN_DOCUMENT));
		Campaign campaign = this.campaignDao.fetchCampaign(document.getCampaignId()).orElseThrow(() -> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		Role role = null;
		
		if (document.getRoleId().isPresent()) {
			role = campaign.getRoles().stream().filter(aRole -> aRole.getId().equals(document.getRoleId().get())).findFirst().get();
		}
		
		this.campaignAuthUtil.checkLoggedInUserIsAdminOrEditForCampaignOrRole(campaign, document.getRoleId().orElse(null), currentUserId);
		
		if (Optional.ofNullable(role).isEmpty()) {
			this.campaignDao.saveCampaign(Campaign.builder().from(campaign).documents(campaign.getDocuments().stream().filter(d -> !d.getDocumentId().equals(documentId)).collect(Collectors.toSet())).build());
		}else {
			this.roleDao.saveRole(Role.builder().from(role).documents(role.getDocuments().stream().filter(d -> !d.getDocumentId().equals(documentId)).collect(Collectors.toSet())).build(), campaign.getId());
		}
		
	}
	
	/**
	* Refer to the CampaignService interface for details 
	*/
	@Override
	public void addRole(UUID campaignId, String name, String description, String currentUserId) {
		
		final UUID roleId = UUID.randomUUID();
		
		Campaign campaign = this.campaignDao.fetchCampaign(campaignId).orElseThrow(()-> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		
		this.campaignAuthUtil.fetchAndValidateContactForCurrentUser(currentUserId);
		this.campaignAuthUtil.checkLoggedInUserIsAdminOrEditForCampaignOrRole(campaign, null, currentUserId);
		
		this.roleDao.saveRole(Role
			.builder()
				.id(roleId)
				.name(name)
				.description(description)
				.created(LocalDateTime.now())
				.participation(Participation
						.builder()
							.campaignId(campaignId)
							.roleId(roleId)
							.contactId(currentUserId)
							.participationId(UUID.randomUUID())
							.type(Participation.ParticipantType.ADMIN)
						.build())
			.build(), campaignId);
		
	}
	
	/**
	* Refer to the CampaignService interface for details
	*/
	@Override
	public void deleteCampaign(UUID campaignId, String name) {
		
		Campaign campaign = this.campaignDao.fetchCampaign(campaignId).orElseThrow(() -> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		
		campaign.getParticipations().stream().filter(p -> p.getContactId().equals(name) && p.getType() == ParticipantType.ADMIN).findFirst().orElseThrow(()-> new IllegalArgumentException(ERR_MSG_NO_ADMIN_ROLE_FOR_USER));
		
		this.campaignDao.deleteById(campaignId);
		
	}

	/**
	* Refer to the CampaignService interface for details
	*/
	@Override
	public void deleteRole(UUID roleId, String name) {
		
		Role role = this.roleDao.fetchRoleById(roleId).orElseThrow(()-> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_ROLE));
		
		role.getParticipations().stream().filter(p -> p.getContactId().equals(name) && p.getType() == ParticipantType.ADMIN).findFirst().orElseThrow(()-> new IllegalArgumentException(ERR_MSG_NO_ADMIN_ROLE_FOR_USER));
	
		this.roleDao.deleteById(roleId);
		
	}
	
	/**
	* Refer to the CampaignService interface for details
	*/
	@Override
	public void addCandidateToCampaign(UUID campaignId, UUID roleId, String candidateId, String currentUser) {
		
		Campaign 	campaign;
		Role 		role = null;
		Candidate 	candidate;
		
		//0. Check user has access to Campaigns
		this.campaignAuthUtil.fetchAndValidateContactForCurrentUser(currentUser);
		
		// 1. Check campaign exists
		campaign = this.campaignDao.fetchCampaign(campaignId).orElseThrow(() -> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		
		// 2. Check Role exists if Role level		
		if (Optional.ofNullable(roleId).isPresent()) {
			role = this.roleDao.fetchRoleById(roleId).orElseThrow(()-> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_ROLE));
		}

		// 3. Check candidate exists
		candidate = this.candidateDao.findCandidateById(candidateId).orElseThrow(()-> new IllegalArgumentException(ERR_MSG_UNKNOWN_CANDIDATE));
		
		// 4. Check is admin or edit participant 
		this.campaignAuthUtil.checkLoggedInUserIsAdminOrEditForCampaignOrRole(campaign, roleId, currentUser);
		
		//5. Add Candidate to Campaign or role
		
		if (Optional.ofNullable(role).isEmpty()) {
			this.campaignDao.saveCampaign(Campaign.builder().from(campaign).candidate(candidate).build());
			this.candidateGroupDao.saveGrouping(CandidateGroup.builder().id(UUID.randomUUID()).campaignId(campaignId).candidateId(candidateId).group(Group.GROUP0).build());
		}else {
			this.roleDao.saveRole(Role.builder().from(role).candidate(candidate).build(), campaignId);
			this.candidateGroupDao.saveGrouping(CandidateGroup.builder().id(UUID.randomUUID()).campaignId(campaignId).roleId(roleId).candidateId(candidateId).group(Group.GROUP0).build());
		}
		
		//6. Add Note for Candidate
		this.addNoteToCampaign(campaignId, roleId, candidateId, "note", "", currentUser);
		
	}
	
	/**
	* Refer to the CampaignService interface for details
	*/
	@Override
	public void deleteCandidateFromCampaign(UUID campaignId, UUID roleId, String candidateId, String currentUser) {
		
		Campaign 	campaign;
		Role 		role = null;
		
		//0. Check user has access to Campaigns
		this.campaignAuthUtil.fetchAndValidateContactForCurrentUser(currentUser);
		
		// 1. Check campaign exists
		campaign = this.campaignDao.fetchCampaign(campaignId).orElseThrow(() -> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		
		// 2. Check Role exists if Role level		
		if (Optional.ofNullable(roleId).isPresent()) {
			role = this.roleDao.fetchRoleById(roleId).orElseThrow(()-> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_ROLE));
		}
	
		// 3. Check is admin or edit participant 
		this.campaignAuthUtil.checkLoggedInUserIsAdminOrEditForCampaignOrRole(campaign, roleId, currentUser);
		
		AtomicBoolean isExternalCandiadte = new AtomicBoolean();
		
		
		if (Optional.ofNullable(role).isEmpty()) {
			campaign.getCandidates().stream().filter(c -> c.getId().equals(candidateId) && c.getType() == Type.EXTERNAL).findAny().ifPresent(_ -> 
				isExternalCandiadte.set(true)
			);
			this.campaignDao.saveCampaign(Campaign.builder().from(campaign).candidates(campaign.getCandidates().stream().filter(c -> !c.getId().equals(candidateId)).collect(Collectors.toSet())).build());
		
			this.candidateGroupDao.findCandidateGroupsForCampaign(campaignId)
				.stream().filter(g -> g.getCandidateId().equals(candidateId))
				.findAny().ifPresent(group -> this.candidateGroupDao.deleteById(group.getId()));
				
		} else {
			role.getCandidates().stream().filter(c -> c.getId().equals(candidateId) && c.getType() == Type.EXTERNAL).findAny().ifPresent(_ -> 
				isExternalCandiadte.set(true)
			);
			this.roleDao.saveRole(Role.builder().from(role).candidates(role.getCandidates().stream().filter(c -> !c.getId().equals(candidateId)).collect(Collectors.toSet())).build(), campaignId);
		
			this.candidateGroupDao.findCandidateGroupsForCampaign(campaignId)
				.stream().filter(g -> g.getCandidateId().equals(candidateId) && g.getRoleId().isPresent() && g.getRoleId().get().equals(roleId))
				.findAny().ifPresent(group -> this.candidateGroupDao.deleteById(group.getId()));
			
		}
		
		if (isExternalCandiadte.get()) {
			this.candidateDao.deleteById(candidateId);
		}
		
	}
	
	/**
	* Refer to the CampaignService interface for details
	*/
	@Override
	public Document fetchDocumentById(UUID documentId, String currentUser) {
		
		this.campaignAuthUtil.fetchAndValidateContactForCurrentUser(currentUser);
		
		Document document = this.documentDao.fetchDocumentById(documentId).orElseThrow(() -> new IllegalArgumentException(ERR_MSG_UNKNOWN_DOCUMENT));
		Campaign campaign = this.campaignDao.fetchCampaign(document.getCampaignId()).orElseThrow(() -> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		
		this.campaignAuthUtil.checkLoggedInUserIsParticipantForCampaignOrRole(campaign, document.getRoleId().orElse(null), currentUser);
		
		return document;
		
	}
	
	/**
	* Refer to the CampaignService interface for details
	*/
	@Override
	public void addExternalCandidateToCampaiginOrRole(UUID campaignId, UUID roleId, Candidate candidate, String currentUser) {
		
		Campaign 	campaign;
		Role 		role = null;
		
		//0. Check user has access to Campaigns
		this.campaignAuthUtil.fetchAndValidateContactForCurrentUser(currentUser);
		
		// 1. Check campaign exists
		campaign = this.campaignDao.fetchCampaign(campaignId).orElseThrow(() -> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		
		// 2. Check Role exists if Role level		
		if (Optional.ofNullable(roleId).isPresent()) {
			role = this.roleDao.fetchRoleById(roleId).orElseThrow(()-> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_ROLE));
		}

		// 4. Check is admin or edit participant 
		this.campaignAuthUtil.checkLoggedInUserIsAdminOrEditForCampaignOrRole(campaign, roleId, currentUser);
		
		candidate = Candidate.builder()
				.from(candidate)
				.type(Type.EXTERNAL)
				.campaignId(campaignId)
				.roleId(roleId)
				.createdBy(currentUser)
				.build();
		
		this.candidateDao.saveCandidate(candidate);
		
		Contact recruiter = campaignAuthUtil.fetchContactFor(currentUser);
		
		EmailRecipient<UUID> recipient = new EmailRecipient<>(UUID.fromString(candidate.getId()), candidate.getId(), ContactType.EXTERNAL_CANDIDATE);
		recipient.setFirstName(candidate.getFirstName());
		recipient.setEmail(candidate.getEmail());
		
		ExternalCandiateAddedToSystemSendEmailCommand command = ExternalCandiateAddedToSystemSendEmailCommand
				.builder()
					.recipients(Set.of(recipient))
					.campaignOrRole(Optional.ofNullable(role).isPresent() ? role.getName() : campaign.getName())
					.recruiterName(recruiter.firstName() + " " + recruiter.surname())
					.recruiterEmail(recruiter.email())
				.build();
		
		this.eventPublisher.publishExternalCandiateMessageSendEmailCommand(command);
		
		//5. Add Candidate to Campaign or role
		
		if (Optional.ofNullable(role).isEmpty()) {
			this.campaignDao.saveCampaign(Campaign.builder().from(campaign).candidate(candidate).build());
			this.candidateGroupDao.saveGrouping(CandidateGroup.builder().id(UUID.randomUUID()).campaignId(campaignId).candidateId(candidate.getId()).group(Group.GROUP0).build());
		}else {
			this.roleDao.saveRole(Role.builder().from(role).candidate(candidate).build(), campaignId);
			this.candidateGroupDao.saveGrouping(CandidateGroup.builder().id(UUID.randomUUID()).campaignId(campaignId).roleId(roleId).candidateId(candidate.getId()).group(Group.GROUP0).build());
		}
		
		//6. Add Note for Candidate
		this.addNoteToCampaign(campaignId, roleId, candidate.getId(), "note", "", currentUser);
		
	}
	
	/**
	* Refer to the CampaignService interface for details
	*/
	@Override
	@Transactional
	public void sendExternalCandiateDataRenentionRenewalMessageSendEmailCommand(Candidate candidate, UUID campaignId, UUID roleId) {
		
		Optional<Campaign> 		campaign 		= this.campaignDao.fetchCampaign(campaignId);
		Optional<Role> 			role 			= roleId == null ? Optional.empty() :   this.roleDao.fetchRoleById(roleId);
		Optional<Contact> 		recruiterOpt 	= this.contactDao.fetchContact(candidate.getCreatedBy());
		
		if (recruiterOpt.isEmpty()) {
			this.rejectExternalCandidateConnectionRequest(UUID.fromString(candidate.getId()));
			return;
		}
		
		if (campaign.isEmpty() && role.isEmpty()) {
			this.rejectExternalCandidateConnectionRequest(UUID.fromString(candidate.getId()));
			return;
		}
		
		recruiterOpt.ifPresent(recruiter -> {
			EmailRecipient<UUID> recipient = new EmailRecipient<>(UUID.fromString(candidate.getId()), candidate.getId(), ContactType.EXTERNAL_CANDIDATE);
			recipient.setFirstName(candidate.getFirstName());
			recipient.setEmail(candidate.getEmail());
			
			ExternalCandiateDataRetentionRenewalSendEmailCommand command = ExternalCandiateDataRetentionRenewalSendEmailCommand
					.builder()
						.recipients(Set.of(recipient))
						.campaignOrRole(role.isPresent() ? role.get().getName() : campaign.get().getName())
						.recruiterName(recruiter.firstName() + " " + recruiter.surname())
						.recruiterEmail(recruiter.email())
					.build();
			
			this.eventPublisher.publishExternalCandiateDataRenentionRenewalMessageSendEmailCommand(command);
			
			
			this.candidateDao.saveCandidate(Candidate.builder().from(candidate).dataRetentionRenewalEmailSent(LocalDateTime.now()).build());
		});
		
	}
	
	/**
	* Sends a message related to either a Campaign or a Role to external candidates. That being. Candidates with no 
	* profile but that have been added to the Campaign/Role by the Recruiter. 
	*/
	@Override
	public void messageExternalCampaignCandidates(UUID campaignId, UUID roleId, Set<String> candidateIds, String message, String currentUser) {
		
		Campaign 			campaign;
		Role 				role 		= null;
		Set<Candidate> 		candidates 	= new HashSet<>();
		
		//0. Check user has access to Campaigns
		Contact contact = this.campaignAuthUtil.fetchAndValidateContactForCurrentUser(currentUser);
		
		// 1. Check campaign exists
		campaign = this.campaignDao.fetchCampaign(campaignId).orElseThrow(() -> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		
		// 2. Check Role exists if Role level		
		if (Optional.ofNullable(roleId).isPresent()) {
			role = this.roleDao.fetchRoleById(roleId).orElseThrow(()-> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_ROLE));
		}

		// 4. Check is admin or edit participant 
		this.campaignAuthUtil.checkLoggedInUserIsAdminOrEditForCampaignOrRole(campaign, roleId, currentUser);
		
		//5. Check candidateIds are associated with specified campaign or role
		if (Optional.ofNullable(roleId).isPresent()) {
			Set<String> ids = role.getCandidates().stream().filter(c -> c.getType() == Type.EXTERNAL).map(c -> c.getId()).collect(Collectors.toSet());
			candidates.addAll(role.getCandidates().stream().filter(c -> c.getType() == Type.EXTERNAL).collect(Collectors.toSet()));
			candidateIds.stream().filter(candidateId -> !ids.contains(candidateId)).collect(Collectors.toSet()).stream().findAny().ifPresent(_ -> {
				throw new IllegalArgumentException(ERR_MSG_UNASSOCIATED_CANDIDATE_ROLE);
			});
		} else {
			Set<String> ids = campaign.getCandidates().stream().filter(c -> c.getType() == Type.EXTERNAL).map(c -> c.getId()).collect(Collectors.toSet());
			candidates.addAll(campaign.getCandidates().stream().filter(c -> c.getType() == Type.EXTERNAL).collect(Collectors.toSet()));
			candidateIds.stream().filter(candidateId -> !ids.contains(candidateId)).collect(Collectors.toSet()).stream().findAny().ifPresent(_ -> {
				throw new IllegalArgumentException(ERR_MSG_UNASSOCIATED_CANDIDATE_CAMPAIGN);
			});
		}
		
		Set<EmailRecipient<UUID>> recipients = new HashSet<>();
		
		candidateIds.stream().forEach(extCandidate -> {
			
			candidates.stream().filter(c -> c.getId().equals(extCandidate)).findAny().ifPresent(candidate -> {
				if (!candidate.isDeleteFromSystem()) {
					EmailRecipient<UUID> recipient = new EmailRecipient<>(UUID.fromString(candidate.getId()), extCandidate, ContactType.EXTERNAL_CANDIDATE);
					recipient.setFirstName(candidate.getFirstName());
					recipient.setEmail(candidate.getEmail());
					recipients.add(recipient);
				}
			});
		});
		
		ExternalCandiateMessageSendEmailCommand command = ExternalCandiateMessageSendEmailCommand
				.builder()
					.recipients(recipients)
					.message(message)
					.campaignOrRole(Optional.ofNullable(role).isPresent() ? role.getName() : campaign.getName())
					.recruiterName(contact.firstName() + " " + contact.surname())
					.recruiterEmail(contact.email())
				.build();
		
		this.eventPublisher.publishSendEmailCommand(command);
		
	}
	
	/**
	* Refer to the CampaignService interface for details
	*/
	@Override
	public void rejectExternalCandidateConnectionRequest(UUID externalCandidateId) {
		
		final String anonymizedDataItem = "-";
		
		this.candidateDao.findCandidateById(externalCandidateId.toString()).ifPresent(candidate -> {
			
			Candidate deletedCandidate = Candidate
					.builder()
					.from(candidate)
					.surname("")
					.jobTitle(anonymizedDataItem)
					.email(anonymizedDataItem)
					.deletedFromSystem(true)
					.lastDataRetentionConfirmation(null)
					.build();
			
			this.candidateDao.saveCandidate(deletedCandidate);
			
		});
		
	}
	
	/**
	* Refer to the CampaignService interface for details
	*/
	@Override
	public void acceptExternalCandidateConnectionRequest(UUID externalCandidateId) {
		this.candidateDao.findCandidateById(externalCandidateId.toString()).ifPresent(candidate -> 
			this.candidateDao.saveCandidate(Candidate.builder().from(candidate).deletedFromSystem(false).lastDataRetentionConfirmation(LocalDateTime.now()).build())
		);
	}
	
	/**
	* Refer to the CampaignService interface for details
	*/
	@Override
	public boolean hasAccess(String currentUserId) {
		
		Contact currentUser = this.contactDao.fetchContact(currentUserId).orElseThrow(() ->new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_CONTACT_NOT_FOUND));
		
		return currentUser.subscriptionType() != SubscriptionType.CREDIT;
		
	}
	
	/**
	* Refer to the CampaignService interface for details
	*/
	@Override
	public Set<Candidate> fetchExternalCandidatesThatMissedAuthorisationCuttoff(LocalDateTime cuttoff) {
		return this.candidateDao.fetchExternalCandidatesThatMissedAuthorisationCuttoff(cuttoff);
	}
	
	/**
	* Refer to the CampaignService interface for details
	*/
	@Override
	public Set<Candidate> fetchExternalCandidatesThatRequireAnnualRenewalAuthorizationEmail(LocalDateTime cuttoff) {
		return this.candidateDao.fetchExternalCandidatesThatRequireAnnualRenewalAuthorizationEmail(cuttoff);
	}

	/**
	* Refer to the CampaignService interface for details
	*/
	@Override
	public Set<Candidate> fetchExternalCandidatesThatMissedAuthorisationAnnualRenewalCuttoff(LocalDateTime cuttoffRenewalEmail, LocalDateTime cuttoff) {
		return this.candidateDao.fetchExternalCandidatesThatMissedAuthorisationAnnualRenewalCuttoff(cuttoffRenewalEmail, cuttoff);
	}
	
	/**
	* Refer to the CampaignService interface for details
	*/
	@Override
	public Set<IMNotification> fetchIMNotificationsForRecruiter(Principal currentUser) {
		return this.imNotificationDao.fetchIMNotificationForRecruiter(currentUser.getName());
	}

	/**
	* Refer to the CampaignService interface for details
	*/
	@Override
	public Set<IMNotification> fetchRecruitersIMNotificationsForCampaign(Principal currentUser, UUID campaignId) {
		return this.imNotificationDao.fetchIMNotificationForCampaign(currentUser.getName(), campaignId);
	}
	
	/**
	* Refer to the CampaignService interface for details
	*/
	@Override
	public void associateListingWithCampaign(UUID listingId, UUID campaignId, UUID roleId, String currentUser) {

		Campaign 	campaign;
		
		//0. Check user has access to Campaigns
		this.campaignAuthUtil.fetchAndValidateContactForCurrentUser(currentUser);
		
		// 1. Check campaign exists
		campaign = this.campaignDao.fetchCampaign(campaignId).orElseThrow(() -> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		
		// 2. Check Role exists if Role level		
		if (Optional.ofNullable(roleId).isPresent()) {
			this.roleDao.fetchRoleById(roleId).orElseThrow(()-> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_ROLE));
		}

		// 4. Check is admin or edit participant 
		this.campaignAuthUtil.checkLoggedInUserIsAdminOrEditForCampaignOrRole(campaign, roleId, currentUser);
		
		
		//.5 Check no existing association for Listing | Campaign | Role combination
		
		boolean exists = false;
		
		if(Optional.ofNullable(roleId).isPresent()) {
			exists = this.campaignListingDao.campaignListingAssociationExists(campaignId, roleId, listingId);
		} else {
			exists = this.campaignListingDao.campaignListingAssociationExists(campaignId, listingId);
		}
		
		CampaignListingRegistration registration = this.campaignListingRegistrationDao.findRegistrationById(listingId).orElseThrow(() -> new IllegalArgumentException(UNKNOWN_LISTING));
		
		if (!registration.listingOwnerId().equals(currentUser)) {
			throw new IllegalArgumentException(NOT_OWNER_LISTING);
		}
		
		if (!exists) {
			this.campaignListingDao.saveCampaignListing(CampaignListing
					.builder()
						.id(UUID.randomUUID())
						.listingId(listingId)
						.campaignId(campaignId)
						.roleId(roleId)
					.build());
		}
		
	}

	/**
	* Refer to the CampaignService interface for details
	*/
	@Override
	public void disassociateListingWithCampaign(UUID campaignListingId, UUID campaignId, UUID roleId, String currentUser) {
		
		Campaign 	campaign;
		
		//0. Check user has access to Campaigns
		this.campaignAuthUtil.fetchAndValidateContactForCurrentUser(currentUser);
		
		// 1. Check campaign exists
		campaign = this.campaignDao.fetchCampaign(campaignId).orElseThrow(() -> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		
		// 2. Check Role exists if Role level		
		if (Optional.ofNullable(roleId).isPresent()) {
			this.roleDao.fetchRoleById(roleId).orElseThrow(()-> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_ROLE));
		}

		// 4. Check is admin or edit participant 
		this.campaignAuthUtil.checkLoggedInUserIsAdminOrEditForCampaignOrRole(campaign, roleId, currentUser);
		
		this.campaignListingDao.deleteById(campaignListingId);
		
		
		//2. TODO: When email table is created we need to remove the emails
		
	}

	@Override
	public void updateCandidateNotes(UUID campaignId, UUID roleId, String candidateId, String notes,
			String currentUser) {
		// TODO Auto-generated method stub
		
	}

	//@Override
	//public void updateCandidateNotes(UUID campaignId, UUID roleId, String candidateId, String notes, String currentUser) {
		
	//	Campaign 	campaign;
		
	//	//0. Check user has access to Campaigns
	//	this.campaignAuthUtil.fetchAndValidateContactForCurrentUser(currentUser);
		
	//	// 1. Check campaign exists
	//	campaign = this.campaignDao.fetchCampaign(campaignId).orElseThrow(() -> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_CAMPAIGN));
		
	//	// 2. Check Role exists if Role level		
	//	if (Optional.ofNullable(roleId).isPresent()) {
	//		this.roleDao.fetchRoleById(roleId).orElseThrow(()-> new IllegalArgumentException(CampaignAuthUtility.ERR_MSG_UNKNOWN_ROLE));
	//	}

	//	// 4. Check is admin or edit participant 
	//	this.campaignAuthUtil.checkLoggedInUserIsAdminOrEditForCampaignOrRole(campaign, roleId, currentUser);
		
	//	if (Optional.ofNullable(roleId).isEmpty()) {
	//		campaign.getCandidates().stream().filter(c -> c.getId().equals(candidateId)).findAny().ifPresent(c -> {
				
				
	//		});
	//	}
		
		
	//}
	
}