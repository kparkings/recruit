package com.arenella.recruit.campaigns.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.arenella.recruit.campaign.dao.CampaignDao;
import com.arenella.recruit.campaign.dao.CampaignEmailEntityDao;
import com.arenella.recruit.campaign.dao.ContactEntityDao;
import com.arenella.recruit.campaign.dao.RoleDao;
import com.arenella.recruit.campaigns.beans.Campaign;
import com.arenella.recruit.campaigns.beans.CampaignEmail;
import com.arenella.recruit.campaigns.beans.Contact;
import com.arenella.recruit.campaigns.beans.Participation;
import com.arenella.recruit.campaigns.beans.Role;
import com.arenella.recruit.campaigns.beans.Contact.SubscriptionType;
import com.arenella.recruit.campaigns.beans.Participation.ParticipantType;

/**
* Unit tests for the CampaignEmailServiceImpl class
*/
@ExtendWith(MockitoExtension.class)
class CampaignEmailServiceImplTest {
	
	@Mock
	private CampaignEmailEntityDao 	mockCampaignEmailDao;
	
	@Mock
	private CampaignDao				mockCampaignDao;
	
	@Mock
	private RoleDao					mockRoleDao;
	
	@Mock
	private ContactEntityDao		mockContactDao;
	
	private CampaignAuthUtility		authUtility;
	
	@InjectMocks
	private CampaignEmailServiceImpl service;
	
	/**
	* Setup test env 
	*/
	@BeforeEach
	void init() {
		this.authUtility = new CampaignAuthUtility(mockContactDao);
		ReflectionTestUtils.setField(service, "authUtility", authUtility);
	}
	
	/**
	* Test case where loggedInUser does not have a paid subscription and cannot
	* retrieve email's 
	*/
	@Test
	void testFetchEmailsForCampaignUserNotPaidUser() {
		
		final UUID		campaignId				= UUID.randomUUID();
		final String 	loggedInUserId 			= "rec2";
		final Contact 	loggedInUserContact 	= new Contact("rec2", "bilbo", "baggins", "bibo@bag.nl", SubscriptionType.CREDIT);
		
		when(this.mockContactDao.fetchContact(loggedInUserId)).thenReturn(Optional.of(loggedInUserContact));
		
		RuntimeException ex = assertThrows(RuntimeException.class, () -> {
			this.service.fetchEmailsForCampaign(campaignId, null, loggedInUserId);
		});
		
		assertEquals(CampaignAuthUtility.ERR_MSG_ADD_CAMPAIGN_FEATURE_UNAVAILABLE, ex.getMessage());
		
	}
	
	/**
	* Tests case where attempt is made to fetch emails
	* and the User is an Admin at Campaign level 
	*/
	@Test
	void testFetchEmailsForCampaignUserIsAdminCampaign() {
	
		final UUID		campaignId				= UUID.randomUUID();
		final String 	loggedInUserId 			= "rec2";
		final Contact 	loggedInUserContact 	= new Contact("rec2", "bilbo", "baggins", "bibo@bag.nl", SubscriptionType.PAID);
		final Campaign	campaign				= Campaign
				.builder()
					.participation(Participation.builder().contactId(loggedInUserId).type(ParticipantType.ADMIN).build())
				.build();
		
		when(this.mockCampaignEmailDao.fetchEmailsForCampaign(campaignId)).thenReturn(Set.of(CampaignEmail.builder().build()));
		when(this.mockCampaignDao.fetchCampaign(campaignId)).thenReturn(Optional.of(campaign));
		when(this.mockContactDao.fetchContact(loggedInUserId)).thenReturn(Optional.of(loggedInUserContact));
		
		Set<CampaignEmail> result = this.service.fetchEmailsForCampaign(campaignId, null, loggedInUserId);
		
		assertEquals(1, result.size());
		
	}
	
	/**
	* Tests case where attempt is made to fetch emails
	* and the User is an Edit at Campaign level 
	*/
	@Test
	void testFetchEmailsForCampaignUserIsEditCampaign() {
		
		final UUID		campaignId				= UUID.randomUUID();
		final String 	loggedInUserId 			= "rec2";
		final Contact 	loggedInUserContact 	= new Contact("rec2", "bilbo", "baggins", "bibo@bag.nl", SubscriptionType.PAID);
		final Campaign	campaign				= Campaign
				.builder()
					.participation(Participation.builder().contactId(loggedInUserId).type(ParticipantType.EDIT).build())
				.build();
		
		when(this.mockCampaignEmailDao.fetchEmailsForCampaign(campaignId)).thenReturn(Set.of(CampaignEmail.builder().build()));
		when(this.mockCampaignDao.fetchCampaign(campaignId)).thenReturn(Optional.of(campaign));
		when(this.mockContactDao.fetchContact(loggedInUserId)).thenReturn(Optional.of(loggedInUserContact));
		
		Set<CampaignEmail> result = this.service.fetchEmailsForCampaign(campaignId, null, loggedInUserId);
		
		assertEquals(1, result.size());
		
	}
	
	/**
	* Tests case where attempt is made to fetch emails
	* and the User is an Edit at Campaign level 
	*/
	@Test
	void testFetchEmailsForCampaignUserIsViewCampaign() {
		
		final UUID		campaignId				= UUID.randomUUID();
		final String 	loggedInUserId 			= "rec2";
		final Contact 	loggedInUserContact 	= new Contact("rec2", "bilbo", "baggins", "bibo@bag.nl", SubscriptionType.PAID);
		final Campaign	campaign				= Campaign
				.builder()
					.participation(Participation.builder().contactId(loggedInUserId).type(ParticipantType.VIEW).build())
				.build();
		
		when(this.mockCampaignEmailDao.fetchEmailsForCampaign(campaignId)).thenReturn(Set.of(CampaignEmail.builder().build()));
		when(this.mockCampaignDao.fetchCampaign(campaignId)).thenReturn(Optional.of(campaign));
		when(this.mockContactDao.fetchContact(loggedInUserId)).thenReturn(Optional.of(loggedInUserContact));
		
		Set<CampaignEmail> result = this.service.fetchEmailsForCampaign(campaignId, null, loggedInUserId);
		
		assertEquals(1, result.size());
		
	}
	
	/**
	* Tests case where attempt is made to retrieve emails but the User has no participation in the Campaign
	* but the loggedIn User is nether and Admin or Edit user 
	*/
	@Test
	void testFetchEmailsForCampaignUserNotParticipantForCampaign() {
		
		final UUID		campaignId				= UUID.randomUUID();
		final String 	loggedInUserId 			= "rec2";
		final Contact 	loggedInUserContact 	= new Contact("rec2", "bilbo", "baggins", "bibo@bag.nl", SubscriptionType.PAID);
		final Campaign	campaign				= Campaign
				.builder()
				.build();
		
		when(this.mockCampaignDao.fetchCampaign(campaignId)).thenReturn(Optional.of(campaign));
		when(this.mockContactDao.fetchContact(loggedInUserId)).thenReturn(Optional.of(loggedInUserContact));
		
		RuntimeException ex = assertThrows(RuntimeException.class, () -> {
			this.service.fetchEmailsForCampaign(campaignId, null, loggedInUserId);
		});
		
		assertEquals(CampaignAuthUtility.ERR_MSG_NO_ADMIN_RIGHTS, ex.getMessage());
		
	}
	
	/**
	* Tests case where attempt is made to fetch emails
	* and the loggedIn User is ADMIN at Role level
	*/
	@Test
	void testFetchEmailsForCampaignUserIsAdminAtRoleLevel() {
		
		final UUID		campaignId				= UUID.randomUUID();
		final UUID		roleId					= UUID.randomUUID();
		final String 	loggedInUserId 			= "rec2";
		final Contact 	loggedInUserContact 	= new Contact("rec2", "bilbo", "baggins", "bibo@bag.nl", SubscriptionType.PAID);
		final Campaign	campaign				= Campaign
				.builder()
					.role(Role
						.builder()
							.id(roleId)
							.participation(Participation.builder().contactId(loggedInUserId).type(ParticipantType.ADMIN).build())
						.build())
				.build();
		
		when(this.mockCampaignEmailDao.fetchEmailsForCampaign(campaignId)).thenReturn(Set.of(CampaignEmail.builder().roleId(roleId).build()));
		when(this.mockCampaignDao.fetchCampaign(campaignId)).thenReturn(Optional.of(campaign));
		when(this.mockContactDao.fetchContact(loggedInUserId)).thenReturn(Optional.of(loggedInUserContact));
		
		Set<CampaignEmail> result = this.service.fetchEmailsForCampaign(campaignId, roleId, loggedInUserId);
		
		assertEquals(1, result.size());
		
	}
	
	/**
	* Tests case where attempt is made to fetch email
	* and the loggedIn User is EDIT at Role level
	*/
	@Test
	void testFetchEmailsForCampaignUserIsEditAtRoleLevel() {
		
		final UUID		campaignId				= UUID.randomUUID();
		final UUID		roleId					= UUID.randomUUID();
		final String 	loggedInUserId 			= "rec2";
		final Contact 	loggedInUserContact 	= new Contact("rec2", "bilbo", "baggins", "bibo@bag.nl", SubscriptionType.PAID);
		final Campaign	campaign				= Campaign
				.builder()
					.role(Role
						.builder()
							.id(roleId)
							.participation(Participation.builder().contactId(loggedInUserId).type(ParticipantType.EDIT).build())
						.build())
				.build();
		
		when(this.mockCampaignEmailDao.fetchEmailsForCampaign(campaignId)).thenReturn(Set.of(CampaignEmail.builder().roleId(roleId).build()));
		when(this.mockCampaignDao.fetchCampaign(campaignId)).thenReturn(Optional.of(campaign));
		when(this.mockContactDao.fetchContact(loggedInUserId)).thenReturn(Optional.of(loggedInUserContact));
		
		Set<CampaignEmail> result = this.service.fetchEmailsForCampaign(campaignId, roleId, loggedInUserId);
		
		assertEquals(1, result.size());
		
	}
	
	/**
	* Tests case where attempt is made to email's
	* and the loggedIn User is View at Role level
	*/
	@Test
	void testFetchEmailsForCampaignUserIsViewAtRoleLevel() {
		
		final UUID		campaignId				= UUID.randomUUID();
		final UUID		roleId					= UUID.randomUUID();
		final String 	loggedInUserId 			= "rec2";
		final Contact 	loggedInUserContact 	= new Contact("rec2", "bilbo", "baggins", "bibo@bag.nl", SubscriptionType.PAID);
		final Campaign	campaign				= Campaign
				.builder()
					.role(Role
						.builder()
							.id(roleId)
							.participation(Participation.builder().contactId(loggedInUserId).type(ParticipantType.VIEW).build())
						.build())
				.build();
		
		when(this.mockCampaignEmailDao.fetchEmailsForCampaign(campaignId)).thenReturn(Set.of(CampaignEmail.builder().roleId(roleId).build()));
		when(this.mockCampaignDao.fetchCampaign(campaignId)).thenReturn(Optional.of(campaign));
		when(this.mockContactDao.fetchContact(loggedInUserId)).thenReturn(Optional.of(loggedInUserContact));
		
		Set<CampaignEmail> result = this.service.fetchEmailsForCampaign(campaignId, roleId, loggedInUserId);
		
		assertEquals(1, result.size());
		
	}
	
	/**
	* Tests case where attempt is made to retrieve email but the email exists at campaign and not role level
	*/
	@Test
	void testFetchEmailsForRoleWhereEmailIsAtCampaignLevel() {
		
		final UUID		campaignId				= UUID.randomUUID();
		final UUID		roleId					= UUID.randomUUID();
		final String 	loggedInUserId 			= "rec2";
		final Contact 	loggedInUserContact 	= new Contact("rec2", "bilbo", "baggins", "bibo@bag.nl", SubscriptionType.PAID);
		final Campaign	campaign				= Campaign
				.builder()
					.role(Role
						.builder()
							.id(roleId)
							.participation(Participation.builder().contactId(loggedInUserId).type(ParticipantType.VIEW).build())
						.build())
				.build();
		
		when(this.mockCampaignEmailDao.fetchEmailsForCampaign(campaignId)).thenReturn(Set.of(CampaignEmail.builder().campaignId(campaignId).build()));
		when(this.mockCampaignDao.fetchCampaign(campaignId)).thenReturn(Optional.of(campaign));
		when(this.mockContactDao.fetchContact(loggedInUserId)).thenReturn(Optional.of(loggedInUserContact));
		
		Set<CampaignEmail> result = this.service.fetchEmailsForCampaign(campaignId, roleId, loggedInUserId);
		
		assertEquals(0, result.size());
		
	}
	
	/**
	* Tests case where attempt is made to retrieve email but the email exists in a different Role
	*/
	@Test
	void testFetchEmailsForRoleWhereEmailIsInDifferentRole() {
		
		final UUID		campaignId				= UUID.randomUUID();
		final UUID		roleId					= UUID.randomUUID();
		final String 	loggedInUserId 			= "rec2";
		final Contact 	loggedInUserContact 	= new Contact("rec2", "bilbo", "baggins", "bibo@bag.nl", SubscriptionType.PAID);
		final Campaign	campaign				= Campaign
				.builder()
					.role(Role
						.builder()
							.id(roleId)
							.participation(Participation.builder().contactId(loggedInUserId).type(ParticipantType.VIEW).build())
						.build())
				.build();
		
		when(this.mockCampaignEmailDao.fetchEmailsForCampaign(campaignId)).thenReturn(Set.of(CampaignEmail.builder().roleId(UUID.randomUUID()).build()));
		when(this.mockCampaignDao.fetchCampaign(campaignId)).thenReturn(Optional.of(campaign));
		when(this.mockContactDao.fetchContact(loggedInUserId)).thenReturn(Optional.of(loggedInUserContact));
		
		Set<CampaignEmail> result = this.service.fetchEmailsForCampaign(campaignId, roleId, loggedInUserId);
		
		assertEquals(0, result.size());
		
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	/**
	* Test case where loggedInUser does not have a paid subscription and cannot
	* update email's 
	*/
	@Test
	void testMarkEmailAsRead() {
		
		final UUID		campaignId				= UUID.randomUUID();
		final UUID 		emailId					= UUID.randomUUID();
		final String 	loggedInUserId 			= "rec2";
		final Contact 	loggedInUserContact 	= new Contact("rec2", "bilbo", "baggins", "bibo@bag.nl", SubscriptionType.CREDIT);
		
		when(this.mockContactDao.fetchContact(loggedInUserId)).thenReturn(Optional.of(loggedInUserContact));
		
		RuntimeException ex = assertThrows(RuntimeException.class, () -> {
			this.service.markEmailAsRead(campaignId, null, emailId, loggedInUserId);
		});
		
		assertEquals(CampaignAuthUtility.ERR_MSG_ADD_CAMPAIGN_FEATURE_UNAVAILABLE, ex.getMessage());
		
	}
	
	/**
	* Tests case where attempt is made to mark email as read
	* and the User is an Admin at Campaign level 
	*/
	@Test
	void testMarkEmailAsReadUserIsAdminCampaign() {
	
		final UUID			campaignId				= UUID.randomUUID();
		final UUID 			emailId					= UUID.randomUUID();
		final String 		loggedInUserId 			= "rec2";
		final Contact 		loggedInUserContact 	= new Contact("rec2", "bilbo", "baggins", "bibo@bag.nl", SubscriptionType.PAID);
		final CampaignEmail email 					= CampaignEmail.builder().campaignId(campaignId).id(emailId).build();
		final Campaign		campaign				= Campaign
				.builder()
					.participation(Participation.builder().contactId(loggedInUserId).type(ParticipantType.ADMIN).build())
				.build();
		
		when(this.mockCampaignEmailDao.fetchEmail(emailId)).thenReturn(Optional.of(email));
		when(this.mockCampaignDao.fetchCampaign(campaignId)).thenReturn(Optional.of(campaign));
		when(this.mockContactDao.fetchContact(loggedInUserId)).thenReturn(Optional.of(loggedInUserContact));
		
		this.service.markEmailAsRead(campaignId, null, emailId, loggedInUserId);
		
		verify(this.mockCampaignEmailDao).saveEmail(any());
		
	}
	
	/**
	* Tests case where attempt is made to mark email as read
	* and the User is an Edit at Campaign level 
	*/
	@Test
	void testMarkEmailAsReadUserIsEditCampaign() {
		
		final UUID			campaignId				= UUID.randomUUID();
		final UUID 			emailId					= UUID.randomUUID();
		final String 		loggedInUserId 			= "rec2";
		final Contact 		loggedInUserContact 	= new Contact("rec2", "bilbo", "baggins", "bibo@bag.nl", SubscriptionType.PAID);
		final CampaignEmail email 					= CampaignEmail.builder().campaignId(campaignId).id(emailId).build();
		final Campaign		campaign				= Campaign
				.builder()
					.participation(Participation.builder().contactId(loggedInUserId).type(ParticipantType.EDIT).build())
				.build();
		
		when(this.mockCampaignEmailDao.fetchEmail(emailId)).thenReturn(Optional.of(email));
		when(this.mockCampaignDao.fetchCampaign(campaignId)).thenReturn(Optional.of(campaign));
		when(this.mockContactDao.fetchContact(loggedInUserId)).thenReturn(Optional.of(loggedInUserContact));
		
		this.service.markEmailAsRead(campaignId, null, emailId, loggedInUserId);
		
		verify(this.mockCampaignEmailDao).saveEmail(any());
		
	}
	
	/**
	* Tests case where attempt is made to mark email as read
	* and the User is an Edit at Campaign level 
	*/
	@Test
	void testMarkEmailAsReadUserIsViewCampaign() {
		
		final UUID			campaignId				= UUID.randomUUID();
		final UUID 			emailId					= UUID.randomUUID();
		final String 		loggedInUserId 			= "rec2";
		final Contact 		loggedInUserContact 	= new Contact("rec2", "bilbo", "baggins", "bibo@bag.nl", SubscriptionType.PAID);
		final CampaignEmail email 					= CampaignEmail.builder().campaignId(campaignId).id(emailId).build();
		final Campaign		campaign				= Campaign
				.builder()
					.participation(Participation.builder().contactId(loggedInUserId).type(ParticipantType.VIEW).build())
				.build();
		
		when(this.mockCampaignEmailDao.fetchEmail(emailId)).thenReturn(Optional.of(email));
		when(this.mockCampaignDao.fetchCampaign(campaignId)).thenReturn(Optional.of(campaign));
		when(this.mockContactDao.fetchContact(loggedInUserId)).thenReturn(Optional.of(loggedInUserContact));
		
		this.service.markEmailAsRead(campaignId, null, emailId, loggedInUserId);
		
		verify(this.mockCampaignEmailDao).saveEmail(any());
		
	}
	
	/**
	* Tests case where attempt is made to mark an email as read but the User has no participation in the Campaign
	* but the loggedIn User is nether and Admin or Edit user 
	*/
	@Test
	void testMarkEmailAsReadUserUserNotParticipantForCampaign() {
		
		final UUID			campaignId				= UUID.randomUUID();
		final UUID 			emailId					= UUID.randomUUID();
		final String 		loggedInUserId 			= "rec2";
		final Contact 		loggedInUserContact 	= new Contact("rec2", "bilbo", "baggins", "bibo@bag.nl", SubscriptionType.PAID);
		final Campaign		campaign				= Campaign
				.builder()
				.build();
		
		when(this.mockCampaignDao.fetchCampaign(campaignId)).thenReturn(Optional.of(campaign));
		when(this.mockContactDao.fetchContact(loggedInUserId)).thenReturn(Optional.of(loggedInUserContact));
		
		RuntimeException ex = assertThrows(RuntimeException.class, () -> {
			this.service.markEmailAsRead(campaignId, null, emailId, loggedInUserId);
		});
		
		assertEquals(CampaignAuthUtility.ERR_MSG_NO_ADMIN_RIGHTS, ex.getMessage());
		
	}
	
	/**
	* Tests case where attempt is made to mark email as read
	* and the loggedIn User is ADMIN at Role level
	*/
	@Test
	void testMarkEmailAsReadUserIsAdminAtRoleLevel() {
		
		final UUID			campaignId				= UUID.randomUUID();
		final UUID			roleId					= UUID.randomUUID();
		final UUID 			emailId					= UUID.randomUUID();
		final String 		loggedInUserId 			= "rec2";
		final Contact 		loggedInUserContact 	= new Contact("rec2", "bilbo", "baggins", "bibo@bag.nl", SubscriptionType.PAID);
		final CampaignEmail email 					= CampaignEmail.builder().campaignId(campaignId).id(emailId).build();
		final Role
				role = Role.builder()
					.id(roleId)
					.participation(Participation.builder().contactId(loggedInUserId).type(ParticipantType.ADMIN).build())
				.build();
		final Campaign campaign	= Campaign
				.builder()
					.role(role)
				.build();
		
		when(this.mockRoleDao.fetchRoleById(roleId)).thenReturn(Optional.of(role));
		when(this.mockCampaignEmailDao.fetchEmail(emailId)).thenReturn(Optional.of(email));
		when(this.mockCampaignDao.fetchCampaign(campaignId)).thenReturn(Optional.of(campaign));
		when(this.mockContactDao.fetchContact(loggedInUserId)).thenReturn(Optional.of(loggedInUserContact));
		
		this.service.markEmailAsRead(campaignId, roleId, emailId, loggedInUserId);
		
		verify(this.mockCampaignEmailDao).saveEmail(any());
		
	}
	
	/**
	* Tests case where attempt is made to mark email email as read
	* and the loggedIn User is EDIT at Role level
	*/
	@Test
	void testMarkEmailAsReadUserIsEditAtRoleLevel() {
		
		final UUID			campaignId				= UUID.randomUUID();
		final UUID			roleId					= UUID.randomUUID();
		final UUID 			emailId					= UUID.randomUUID();
		final String 		loggedInUserId 			= "rec2";
		final Contact 		loggedInUserContact 	= new Contact("rec2", "bilbo", "baggins", "bibo@bag.nl", SubscriptionType.PAID);
		final CampaignEmail email 					= CampaignEmail.builder().campaignId(campaignId).id(emailId).build();
		
		final Role role = Role
				.builder()
				.id(roleId)
				.participation(Participation.builder().contactId(loggedInUserId).type(ParticipantType.EDIT).build())
			.build();
		
		final Campaign	campaign = Campaign
				.builder()
					.role(role)
				.build();
		
		when(this.mockRoleDao.fetchRoleById(roleId)).thenReturn(Optional.of(role));
		when(this.mockCampaignEmailDao.fetchEmail(emailId)).thenReturn(Optional.of(email));
		when(this.mockCampaignDao.fetchCampaign(campaignId)).thenReturn(Optional.of(campaign));
		when(this.mockContactDao.fetchContact(loggedInUserId)).thenReturn(Optional.of(loggedInUserContact));
		
		this.service.markEmailAsRead(campaignId, roleId, emailId, loggedInUserId);
		
		verify(this.mockCampaignEmailDao).saveEmail(any());
		
	}
	
	/**
	* Tests case where attempt is made to mark email as read
	* and the loggedIn User is View at Role level
	*/
	@Test
	void testMarkEmailAsReadUserIsViewAtRoleLevel() {
			
		final UUID			campaignId				= UUID.randomUUID();
		final UUID			roleId					= UUID.randomUUID();
		final UUID 			emailId					= UUID.randomUUID();
		final String 		loggedInUserId 			= "rec2";
		final Contact 		loggedInUserContact 	= new Contact("rec2", "bilbo", "baggins", "bibo@bag.nl", SubscriptionType.PAID);
		final CampaignEmail email 					= CampaignEmail.builder().campaignId(campaignId).id(emailId).build();
		final Role role = Role
				.builder()
				.id(roleId)
				.participation(Participation.builder().contactId(loggedInUserId).type(ParticipantType.VIEW).build())
			.build();
		
		final Campaign	campaign = Campaign
				.builder()
					.role(role)
				.build();
		
		when(this.mockRoleDao.fetchRoleById(roleId)).thenReturn(Optional.of(role));
		when(this.mockCampaignEmailDao.fetchEmail(emailId)).thenReturn(Optional.of(email));
		when(this.mockCampaignDao.fetchCampaign(campaignId)).thenReturn(Optional.of(campaign));
		when(this.mockContactDao.fetchContact(loggedInUserId)).thenReturn(Optional.of(loggedInUserContact));
		
		this.service.markEmailAsRead(campaignId, roleId, emailId, loggedInUserId);
		
		verify(this.mockCampaignEmailDao).saveEmail(any());
		
	}
	
	/**
	* Tests case where attempt is made to mark email as read but the email exists at campaign and not role level
	*/
	@Test
	void testMarkEmailAsReadWhereEmailIsAtCampaignLevel() {
		
		final UUID		campaignId				= UUID.randomUUID();
		final UUID		roleId					= UUID.randomUUID();
		final UUID 			emailId					= UUID.randomUUID();
		final String 	loggedInUserId 			= "rec2";
		final Contact 	loggedInUserContact 	= new Contact("rec2", "bilbo", "baggins", "bibo@bag.nl", SubscriptionType.PAID);
		final Role role = Role
		.builder()
			.id(roleId)
			.participation(Participation.builder().contactId(loggedInUserId).type(ParticipantType.VIEW).build())
		.build();
		final Campaign	campaign				= Campaign
				.builder()
					.role(role)
				.build();
		
		when(this.mockCampaignDao.fetchCampaign(campaignId)).thenReturn(Optional.of(campaign));
		when(this.mockContactDao.fetchContact(loggedInUserId)).thenReturn(Optional.of(loggedInUserContact));
		
		RuntimeException ex = assertThrows(RuntimeException.class, () -> {
			this.service.markEmailAsRead(campaignId, null, emailId, loggedInUserId);
		});
		
		assertEquals(CampaignAuthUtility.ERR_MSG_NO_ADMIN_RIGHTS, ex.getMessage());
		
	}
	
	/**
	* Tests case where attempt is made to retrieve email but the email exists in a different Role
	*/
	@Test
	void testMarkEmailAsReadForRoleWhereEmailIsInDifferentRole() {
		
		final UUID		campaignId				= UUID.randomUUID();
		final UUID		roleId					= UUID.randomUUID();
		final UUID 		emailId					= UUID.randomUUID();
		final String 	loggedInUserId 			= "rec2";
		final Contact 	loggedInUserContact 	= new Contact("rec2", "bilbo", "baggins", "bibo@bag.nl", SubscriptionType.PAID);
		final Campaign	campaign				= Campaign
				.builder()
					.role(Role
						.builder()
							.id(roleId)
							.participation(Participation.builder().contactId(loggedInUserId).type(ParticipantType.VIEW).build())
						.build())
				.build();
		
		when(this.mockCampaignDao.fetchCampaign(campaignId)).thenReturn(Optional.of(campaign));
		when(this.mockContactDao.fetchContact(loggedInUserId)).thenReturn(Optional.of(loggedInUserContact));
		
		RuntimeException ex = assertThrows(RuntimeException.class, () -> {
			this.service.markEmailAsRead(campaignId, null, emailId, loggedInUserId);
		});
		
		assertEquals(CampaignAuthUtility.ERR_MSG_NO_ADMIN_RIGHTS, ex.getMessage());
		
	}
	
}