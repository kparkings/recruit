package com.arenella.recruit.campaigns.adapters;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.arenella.recruit.adapters.events.CandidateDeletedEvent;
import com.arenella.recruit.adapters.events.CandidateUpdateEvent;
import com.arenella.recruit.adapters.events.CandidateUpdatedEvent;
import com.arenella.recruit.adapters.events.IMMessageCreatedEvent;
import com.arenella.recruit.adapters.events.IMMessageReadEvent;
import com.arenella.recruit.adapters.events.InternalEmailSentEvent;
import com.arenella.recruit.adapters.events.ListingAddedEvent;
import com.arenella.recruit.adapters.events.ListingDeletedEvent;
import com.arenella.recruit.adapters.events.RecruiterCreatedEvent;
import com.arenella.recruit.adapters.events.RecruiterDeletedEvent;
import com.arenella.recruit.adapters.events.RecruiterNoOpenSubscriptionEvent;
import com.arenella.recruit.adapters.events.RecruiterUpdatedEvent;
import com.arenella.recruit.adapters.events.SubscriptionAddedEvent;
import com.arenella.recruit.campaign.dao.CampaignDao;
import com.arenella.recruit.campaign.dao.CampaignEmailEntityDao;
import com.arenella.recruit.campaign.dao.CampaignIMNotificationDao;
import com.arenella.recruit.campaign.dao.CampaignListingDao;
import com.arenella.recruit.campaign.dao.CampaignListingRegistrationDao;
import com.arenella.recruit.campaign.dao.CandidateEntityDao;
import com.arenella.recruit.campaign.dao.ContactEntityDao;
import com.arenella.recruit.campaign.dao.RoleDao;
import com.arenella.recruit.campaigns.beans.Contact.SubscriptionType;
import com.arenella.recruit.campaigns.beans.IMNotification;
import com.arenella.recruit.candidates.adapters.CandidateCreatedEvent;
import com.arenella.recruit.emailservice.beans.Email.EmailTopic;
import com.arenella.recruit.campaigns.beans.CampaignEmail;
import com.arenella.recruit.campaigns.beans.CampaignEmailAttachment;
import com.arenella.recruit.campaigns.beans.CampaignListingRegistration;
import com.arenella.recruit.campaigns.beans.Candidate;
import com.arenella.recruit.campaigns.beans.Candidate.Type;
import com.arenella.recruit.campaigns.beans.Contact;

/**
* Listener handles incoming events form external services
*/
@Service
public class CampaignsMonolithExternalEventListener implements CampaignsExternalEventListener{

	private final ContactEntityDao 					contactDao;
	private final CandidateEntityDao 				candidateDao;
	private final CampaignDao						campaignDao;
	private final RoleDao							roleDao;
	private final CampaignIMNotificationDao 		imNotificationDao;
	private final CampaignEmailEntityDao			campaignEmailDao;
	private final CampaignListingDao				campaignListingDao;
	private final CampaignListingRegistrationDao	listingRegistrationDao;
	
	/**
	* Constructor
	* @param contactDao 			- Repository for interacting with Contacts
	* @param candidateDao 			- Repository for interacting with Candidates
	* @param campaignDao			- Repository for interacting with Campaigns
	* @param roleDao				- Repository for interacting with Roles
	* @param imNotificationDao		- Repository for interaction with IM Notifications
	* @param listingRegistrationDao - Repository for interactions with Listing registration
	*/
	public CampaignsMonolithExternalEventListener(
			ContactEntityDao 				contactDao, 
			CandidateEntityDao 				candidateDao, 
			CampaignDao 					campaignDao,
			RoleDao							roleDao,
			CampaignIMNotificationDao 		imNotificationDao,
			CampaignEmailEntityDao			campaignEmailDao,
			CampaignListingDao				campaignListingDao,
			CampaignListingRegistrationDao	listingRegistrationDao) {
		this.contactDao 				= contactDao;
		this.candidateDao 				= candidateDao;
		this.campaignDao 				= campaignDao;
		this.roleDao					= roleDao;
		this.imNotificationDao 			= imNotificationDao;
		this.campaignEmailDao 			= campaignEmailDao;
		this.campaignListingDao 		= campaignListingDao;
		this.listingRegistrationDao 	= listingRegistrationDao;
		
	}
	
	/**
	* Refer to the interface CampaignsExternalEventListener for details 
	*/
	@Override
	public void listenForRecruiterCreatedEvent(RecruiterCreatedEvent event) {
		
		if (this.contactDao.fetchContact(event.getRecruiterId()).isPresent()) {
			return ;
		}
		
		Contact contact = new Contact (event.getRecruiterId(), event.getFirstName(), event.getSurname(), event.getEmail(), SubscriptionType.CREDIT);
		
		this.contactDao.saveContact(contact);
	}

	/**
	* Refer to the interface CampaignsExternalEventListener for details 
	*/
	@Override
	public void listenForRecruiterUpdatedEvent(RecruiterUpdatedEvent event) {
		this.contactDao.fetchContact(event.getRecruiterId()).ifPresent(recruiter ->{
			Contact contact = new Contact (event.getRecruiterId(), event.getFirstName(), event.getSurname(), event.getEmail(), recruiter.subscriptionType());
			this.contactDao.saveContact(contact);
		});
	}

	/**
	* Refer to the interface CampaignsExternalEventListener for details 
	*/
	@Override
	public void listenForSubscriptionAddedEvent(SubscriptionAddedEvent event) {
		
		this.contactDao.fetchContact(event.getRecruiterId()).ifPresent(c ->{
			Contact contact = new Contact (c.id(), c.firstName(), c.surname(), c.email(), event.getSubscriptionType().toString().equals("CREDIT_BASED_SUBSCRIPTION") ? SubscriptionType.CREDIT : SubscriptionType.PAID);
			this.contactDao.saveContact(contact);
		});
		
	}

	/**
	* Refer to the interface CampaignsExternalEventListener for details 
	*/
	@Override
	public void listenForRecruiterNoOpenSubscriptionsEvent(RecruiterNoOpenSubscriptionEvent event) {
		this.contactDao.fetchContact(event.geRecruiterId()).ifPresent(c ->{
			Contact contact = new Contact (c.id(), c.firstName(), c.surname(), c.email(), SubscriptionType.CREDIT);
			this.contactDao.saveContact(contact);
		});
	}

	/**
	* Refer to the interface CampaignsExternalEventListener for details 
	*/
	@Override
	public void listenForRecruiterAccountDeletedEvent(RecruiterDeletedEvent event) {
		this.contactDao.fetchContact(event.getRecruiterId()).ifPresent(_ ->
			this.contactDao.deleteById(event.getRecruiterId())
		);
	}

	/**
	* Refer to the interface CampaignsExternalEventListener for details 
	*/
	@Override
	public void listenForRecruiterDeletedEvent(RecruiterDeletedEvent event) {
		this.contactDao.fetchContact(event.getRecruiterId()).ifPresent(_ -> this.contactDao.deleteById(event.getRecruiterId()));
	}

	/**
	* Refer to the interface CampaignsExternalEventListener for details 
	*/
	@Override
	public void listenFor(CandidateUpdateEvent candidateUpdateEvent) {
		
		this.candidateDao.findCandidateById(""+candidateUpdateEvent.getCandidateId()).ifPresent(c -> 
			
			this.candidateDao.saveCandidate(Candidate
					.builder()
					.from(c)
					.firstName(candidateUpdateEvent.getFirstName())
					.surname(candidateUpdateEvent.getSurname())
					.jobTitle(candidateUpdateEvent.getRoleSought())
					.build())
		);
		
	}

	/**
	* Refer to the interface CampaignsExternalEventListener for details 
	*/
	@Override
	public void listenFor(CandidateDeletedEvent candidateDeletedEvent) {
		
		this.candidateDao.findCandidateById(""+candidateDeletedEvent.getCandidateId()).ifPresent(c -> 
		
			this.candidateDao.saveCandidate(Candidate
				.builder()
				.from(c)
				.email("NA")
				.surname("NA")
				.build())
		);
		
	}

	/**
	* Refer to the interface CampaignsExternalEventListener for details 
	*/
	@Override
	public void listenFor(CandidateUpdatedEvent candidateUpdatedEvent) {
		this.candidateDao.findCandidateById(candidateUpdatedEvent.getCandidateId()).ifPresent(c -> 
			
			this.candidateDao.saveCandidate(Candidate
					.builder()
					.from(c)
					.firstName(candidateUpdatedEvent.getFirstName())
					.surname(candidateUpdatedEvent.getSurname())
					.email(candidateUpdatedEvent.getEmail())
					.build())
		);
		
	}

	/**
	* Refer to the interface CampaignsExternalEventListener for details 
	*/
	@Override
	public void listenFor(CandidateCreatedEvent candidateCreatedEvent) {
	
		if (this.candidateDao.existsById(candidateCreatedEvent.getCandidateId())) {
			return;
		}
		
		this.candidateDao.saveCandidate(Candidate
				.builder()
					.countryCode(candidateCreatedEvent.getCountry().getIsoCode())
					.deletedFromSystem(false)
					.email(candidateCreatedEvent.getEmail())
					.firstName(candidateCreatedEvent.getFirstname())
					.id(candidateCreatedEvent.getCandidateId())
					.jobTitle(candidateCreatedEvent.getRoleSought())
					.surname(candidateCreatedEvent.getSurname())
					.type(Type.INTERNAL)
				.build());
		
	}

	/**
	* Refer to the interface CampaignsExternalEventListener for details 
	*/
	@Override
	public void listenFor(IMMessageCreatedEvent imMessageCreatedEvent) {
		
		/**
		* Campaign level notification identified 
		*/
		this.campaignDao.fetchCampaignsForCandidate(imMessageCreatedEvent.getSenderId()).stream().forEach(campaign -> {
			campaign.getParticipations().stream().filter(participant -> participant.getContactId().equals(imMessageCreatedEvent.getRecipientId())).findAny().ifPresent(_ -> 
				this.imNotificationDao.addNotification(IMNotification
						.builder()
							.notificationId(UUID.randomUUID())
							.campaignId(campaign.getId())
							.candidateId(imMessageCreatedEvent.getSenderId())
							.recruiterId(imMessageCreatedEvent.getRecipientId())
						.build())
			);
		});
		
		this.roleDao.fetchRolesForCandidate(imMessageCreatedEvent.getSenderId()).stream().forEach(role -> {
			role.getParticipations().stream().filter(participant -> participant.getContactId().equals(imMessageCreatedEvent.getRecipientId())).findAny().ifPresent(_ -> 
				this.imNotificationDao.addNotification(IMNotification
						.builder()
							.notificationId(UUID.randomUUID())
							.campaignId(role.getCampaignId())
							.roleId(role.getId())
							.candidateId(imMessageCreatedEvent.getSenderId())
							.recruiterId(imMessageCreatedEvent.getRecipientId())
						.build())
			);
		});
		
	}

	/**
	* Refer to the interface CampaignsExternalEventListener for details 
	*/
	@Override
	public void listenFor(IMMessageReadEvent imMessageReadEvent) {
		
		/**
		* Campaign level notification identified 
		*/
		this.imNotificationDao.fetchNotificationsBetweenRecruiterAndCandodate(imMessageReadEvent.getRecipientId(), imMessageReadEvent.getSenderId()).stream().forEach(n -> 
			this.imNotificationDao.deleteById(n.getNotificationId())
		);
		
	}

	/**
	* Refer to the interface CampaignsExternalEventListener for details 
	*/
	@Override
	public void listenFor(InternalEmailSentEvent event) {

		if (!event.getEmailTopic().equals(EmailTopic.LISTING_RECRUITER_CONTACT_REQUEST)) {
			return;
		}
		
		if (event.getExternalReference().isEmpty()) {
			return;
		}
		
		event.getExternalReference().ifPresent(externalId -> {
			
			UUID listingId = UUID.fromString(externalId);
				
			this.campaignListingDao.getAssociationForListing(listingId).stream().forEach(association -> {
				
				UUID emailId = UUID.randomUUID();
				
				Set<CampaignEmailAttachment> attachments = event.getAttachments().stream().map(a -> CampaignEmailAttachment
						.builder()
						.attachmentId(UUID.randomUUID())
						.emailId(emailId)
						.name(a.name())
						.fileType(CampaignEmailAttachment.FileType.valueOf(a.fileType().toString()))
						.fileBytes(a.fileBytes())
						.build()).collect(Collectors.toSet());
				
				
				this.campaignEmailDao.saveEmail(CampaignEmail
						.builder()
							.id(emailId)
							.campaignId(association.getCampaignId())
							.roleId(association.getRoleId().orElse(null))
							.externalEmailId(event.getId())
							.senderName(event.getSenderFirstName())
							.senderEmail(event.getSenderEmail())
							.owningRecruiterId(event.getRecipientContactId())
							.subject(event.getTitle())
							.body(event.getBody())
							.attachments(attachments)
							.readByAtLeastOneUser(false)
							.created(event.getCreated())
						.build());
				
			});
			
		});
			
	}

	/**
	* Refer to the interface CampaignsExternalEventListener for details 
	*/
	@Override
	public void listenFor(ListingAddedEvent event) {
		this.listingRegistrationDao.saveCampaignListingRegistration(new CampaignListingRegistration(event.listingId(), event.listingOwnerId()));
	}

	/**
	* Refer to the interface CampaignsExternalEventListener for details 
	*/
	@Override
	public void listenFor(ListingDeletedEvent event) {
		this.listingRegistrationDao.deleteById(event.listingId());
	}

}