package com.arenella.recruit.emailservice.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ScheduledExecutorService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import com.arenella.recruit.emailservice.adapters.EmailExternalEventPublisher;
import com.arenella.recruit.emailservice.adapters.RequestSendEmailCommand;
import com.arenella.recruit.emailservice.beans.Contact;
import com.arenella.recruit.emailservice.beans.Email;
import com.arenella.recruit.emailservice.beans.Email.EmailRecipient;
import com.arenella.recruit.emailservice.beans.Email.EmailRecipient.ContactType;
import com.arenella.recruit.emailservice.beans.Email.EmailTopic;
import com.arenella.recruit.emailservice.beans.Email.EmailType;
import com.arenella.recruit.emailservice.beans.Email.Sender;
import com.arenella.recruit.emailservice.beans.Email.Sender.SenderType;
import com.arenella.recruit.emailservice.beans.Email.Status;
import com.arenella.recruit.emailservice.dao.ContactDao;
import com.arenella.recruit.emailservice.dao.EmailServiceDao;

/**
* Unit tests for the EmailDispatcherService class
* @author K Parkings
*/
@ExtendWith(MockitoExtension.class)
class EmailDispatcherServiceTest {

	@InjectMocks
	private EmailDispatcherService 			service;
	
	@Mock
	private JavaMailSender 					senderMock;
	
	@Mock
	private EmailServiceDao 				emailDaoMock;
	
	@Mock
	private ScheduledExecutorService 		schedulerMock;
	
	@Mock
	private ContactDao						mockContactDao;
	
	@Mock
	private Sender<?>						mockSender;
	
	@Mock
	private EmailExternalEventPublisher 	mockEmailExternalEventPublisher;
	
	@Spy
	private EmailTemplateFactory 			templateFacotry 	= new EmailTemplateFactory();
	
	/**
	* Sets up test environment
	* @throws Exception
	*/
	@BeforeEach
	void init() {
		ReflectionTestUtils.setField(service, "scheduler", schedulerMock);
	}
	
	/**
	* Tests that each email stored in the DB but not yet sent is rescheduled when 
	* the service starts.
	* @throws Exception
	*/
	@Test
	void testSendingOfPreviouslyPersistedButUnsendEmails() {
		
		final Set<Email> emails = 
				Set.of(
					Email.builder().build(),
					Email.builder().build(),
					Email.builder().build());
	
		Mockito.when(this.emailDaoMock.fetchEmailsByStatus(Status.TO_OUTBOX)).thenReturn(emails);
		
		this.service.init();
	
		Mockito.verify(schedulerMock, Mockito.times(emails.size())).schedule(Mockito.any(Runnable.class), Mockito.anyLong(), Mockito.any());
		
		verify(this.mockEmailExternalEventPublisher, never()).publish(any());
		
	}
	
	/**
	* Test command is converted to Email and Email is persisted
	* @throws Exception
	*/
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Test
	void testHandleSendEmailCommand_system_external() {
		
		Email.EmailRecipient<UUID> recipient1 = new Email.EmailRecipient("one", "rec1", ContactType.RECRUITER);
		Email.EmailRecipient<UUID> recipient2 = new Email.EmailRecipient("two", "rec2", ContactType.RECRUITER);
		
		Mockito.when(this.mockContactDao.getById(Mockito.any())).thenReturn(Optional.of(new Contact("", ContactType.RECRUITER, "", "", "")));
		
		this.service.handleSendEmailCommand(RequestSendEmailCommand.builder().sender(mockSender).emailType(EmailType.SYSTEM_EXTERN).recipients(Set.of(recipient1, recipient2)).topic(EmailTopic.ACCOUNT_CREATED).persistable(true).build());
		
		Mockito.verify(this.emailDaoMock, Mockito.times(2)).saveEmail(Mockito.any(Email.class));
		
		verify(this.mockEmailExternalEventPublisher, never()).publish(any());
		
	}
	
	/**
	* Test in case unregistered user is recipient the given email address is used
	* @throws Exception
	*/
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Test
	void testHandleSendEmailCommand_recipient_unregistered_user() {
		
		ArgumentCaptor<Email> argCapt = ArgumentCaptor.forClass(Email.class);
		
		final String email = "kp@ext-arenella-ict-test.nl";
		
		Email.EmailRecipient<UUID> recipient1 = new Email.EmailRecipient("one", email, ContactType.UNREGISTERED_USER);
		
		Mockito.doNothing().when(this.emailDaoMock).saveEmail(argCapt.capture());
		this.service.handleSendEmailCommand(RequestSendEmailCommand.builder().sender(mockSender).emailType(EmailType.SYSTEM_EXTERN).recipients(Set.of(recipient1)).topic(EmailTopic.ACCOUNT_CREATED).persistable(true).build());
		
		Mockito.verify(this.emailDaoMock, Mockito.times(1)).saveEmail(Mockito.any(Email.class));
		Mockito.verify(this.mockContactDao, Mockito.never()).getById(Mockito.any());
		
		EmailRecipient emailRecipient = argCapt.getValue().getRecipients().stream().findFirst().get();
		
		assertEquals(email, emailRecipient.getEmailAddress());
		
		verify(this.mockEmailExternalEventPublisher, never()).publish(any());
		
	}
	
	/**
	* Test command is converted to Email and Email is persisted
	* @throws Exception
	*/
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Test
	void testHandleSendEmailCommand_system_Internal() {
		
		Email.EmailRecipient<UUID> recipient1 = new Email.EmailRecipient("one", "rec1", ContactType.RECRUITER);
		Email.EmailRecipient<UUID> recipient2 = new Email.EmailRecipient("two", "rec2", ContactType.RECRUITER);
		
		Mockito.when(this.mockContactDao.getById(Mockito.any())).thenReturn(Optional.of(new Contact("", ContactType.RECRUITER, "", "", "")));
		
		this.service.handleSendEmailCommand(RequestSendEmailCommand.builder().sender(mockSender).emailType(EmailType.SYSTEM_INTERN).recipients(Set.of(recipient1, recipient2)).topic(EmailTopic.ACCOUNT_CREATED).persistable(true).build());
		
		Mockito.verify(this.emailDaoMock, Mockito.times(2)).saveEmail(Mockito.any(Email.class));
		
		verify(this.mockEmailExternalEventPublisher, never()).publish(any());
		
	}
	
	/**
	* Test command is converted to Email and Email is persisted
	* @throws Exception
	*/
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Test
	void testHandleSendEmailCommand_external() {
		
		Email.EmailRecipient<UUID> recipient1 = new Email.EmailRecipient("one", "rec1", ContactType.RECRUITER);
		Email.EmailRecipient<UUID> recipient2 = new Email.EmailRecipient("two", "rec2", ContactType.RECRUITER);
		
		Mockito.when(this.mockContactDao.getById(Mockito.any())).thenReturn(Optional.empty());
		Mockito.when(this.mockContactDao.getById(Mockito.any())).thenReturn(Optional.of(new Contact("", ContactType.RECRUITER, "", "", "")));
		
		this.service.handleSendEmailCommand(RequestSendEmailCommand.builder().sender(mockSender).emailType(EmailType.EXTERN).recipients(Set.of(recipient1, recipient2)).topic(EmailTopic.ACCOUNT_CREATED).persistable(true).build());
		
		Mockito.verify(this.emailDaoMock, Mockito.times(2)).saveEmail(Mockito.any(Email.class));
		
		verify(this.mockEmailExternalEventPublisher, never()).publish(any());
		
	}
	
	/**
	* Test command is converted to Email and Email is not persisted if command is set to non persisted
	* @throws Exception
	*/
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Test
	void testHandleSendEmailCommand_external_not_persisted() {
		
		Email.EmailRecipient<UUID> recipient1 = new Email.EmailRecipient("one", "rec1", ContactType.RECRUITER);
		Email.EmailRecipient<UUID> recipient2 = new Email.EmailRecipient("two", "rec2", ContactType.RECRUITER);
		
		Mockito.when(this.mockContactDao.getById(Mockito.any())).thenReturn(Optional.of(new Contact("", ContactType.RECRUITER, "", "", "")));
		
		this.service.handleSendEmailCommand(RequestSendEmailCommand.builder().sender(mockSender).emailType(EmailType.EXTERN).recipients(Set.of(recipient1, recipient2)).topic(EmailTopic.ACCOUNT_CREATED).persistable(false).build());
		
		Mockito.verify(this.emailDaoMock, Mockito.times(0)).saveEmail(Mockito.any(Email.class));
		
		verify(this.mockEmailExternalEventPublisher, never()).publish(any());
		
	}
	
	/**
	* Test command is converted to Email and Email is persisted
	* @throws Exception
	*/
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Test
	void testHandleSendEmailCommand_Internal() {
		
		Email.EmailRecipient<UUID> recipient1 = new Email.EmailRecipient("one", "rec1", ContactType.RECRUITER);
		Email.EmailRecipient<UUID> recipient2 = new Email.EmailRecipient("two", "rec2", ContactType.RECRUITER);
		
		Mockito.when(this.mockContactDao.getById(Mockito.any())).thenReturn(Optional.of(new Contact("", ContactType.RECRUITER, "", "", "")));
		
		this.service.handleSendEmailCommand(RequestSendEmailCommand.builder().sender(mockSender).emailType(EmailType.INTERN).recipients(Set.of(recipient1, recipient2)).topic(EmailTopic.ACCOUNT_CREATED).persistable(true).build());
		
		Mockito.verify(this.emailDaoMock, Mockito.times(2)).saveEmail(Mockito.any(Email.class));
		
		verify(this.mockEmailExternalEventPublisher, times(2)).publish(any());
		
	}
	
	/**
	* Test status for external
	* @throws Exception
	*/
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Test
	void testHandleSendEmailCommand_status_extern() {
		
		ArgumentCaptor<Email> emailAc = ArgumentCaptor.forClass(Email.class);
		
		Email.EmailRecipient<UUID> recipient1 = new Email.EmailRecipient("two", "rec2", ContactType.RECRUITER);
		
		Mockito.when(this.mockContactDao.getById(Mockito.any())).thenReturn(Optional.of(new Contact("", ContactType.RECRUITER, "", "", "")));
		Mockito.doNothing().when(this.emailDaoMock).saveEmail(emailAc.capture());
		
		this.service.handleSendEmailCommand(RequestSendEmailCommand.builder().sender(mockSender).emailType(EmailType.EXTERN).recipients(Set.of(recipient1)).topic(EmailTopic.ACCOUNT_CREATED).persistable(true).build());
		
		assertEquals(Status.TO_OUTBOX, emailAc.getValue().getStatus());
		
		verify(this.mockEmailExternalEventPublisher, never()).publish(any());
		
	}
	
	/**
	* Test status for system external
	* @throws Exception
	*/
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Test
	void testHandleSendEmailCommand_status_system_extern() {
		
		ArgumentCaptor<Email> emailAc = ArgumentCaptor.forClass(Email.class);
		
		Email.EmailRecipient<UUID> recipient1 = new Email.EmailRecipient("two", "rec2", ContactType.RECRUITER);
		
		Mockito.when(this.mockContactDao.getById(Mockito.any())).thenReturn(Optional.of(new Contact("", ContactType.RECRUITER, "", "", "")));
		Mockito.doNothing().when(this.emailDaoMock).saveEmail(emailAc.capture());
		
		this.service.handleSendEmailCommand(RequestSendEmailCommand.builder().sender(mockSender).emailType(EmailType.EXTERN).recipients(Set.of(recipient1)).topic(EmailTopic.ACCOUNT_CREATED).persistable(true).build());
		
		assertEquals(Status.TO_OUTBOX, emailAc.getValue().getStatus());
		
		verify(this.mockEmailExternalEventPublisher, never()).publish(any());
		
	}
	
	/**
	* Test status for system internal
	* @throws Exception
	*/
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Test
	void testHandleSendEmailCommand_status_system_intern() {
		
		ArgumentCaptor<Email> emailAc = ArgumentCaptor.forClass(Email.class);
		
		Email.EmailRecipient<UUID> recipient1 = new Email.EmailRecipient("two", "rec2", ContactType.RECRUITER);
		
		Mockito.when(this.mockContactDao.getById(Mockito.any())).thenReturn(Optional.of(new Contact("", ContactType.RECRUITER, "", "", "")));
		Mockito.doNothing().when(this.emailDaoMock).saveEmail(emailAc.capture());
		
		this.service.handleSendEmailCommand(RequestSendEmailCommand.builder().sender(mockSender).emailType(EmailType.SYSTEM_INTERN).recipients(Set.of(recipient1)).topic(EmailTopic.ACCOUNT_CREATED).persistable(true).build());
		
		assertEquals(Status.SENT_INTERN, emailAc.getValue().getStatus());
		
		verify(this.mockEmailExternalEventPublisher, never()).publish(any());
		
	}
	
	/**
	* Test status for internal
	* @throws Exception
	*/
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Test
	void testHandleSendEmailCommand_status_intern() {
		
		ArgumentCaptor<Email> emailAc = ArgumentCaptor.forClass(Email.class);
		
		Email.EmailRecipient<UUID> recipient1 = new Email.EmailRecipient("two", "rec2", ContactType.RECRUITER);
		
		Mockito.when(this.mockContactDao.getById(Mockito.any())).thenReturn(Optional.of(new Contact("", ContactType.RECRUITER, "", "", "")));
		Mockito.doNothing().when(this.emailDaoMock).saveEmail(emailAc.capture());
		
		this.service.handleSendEmailCommand(RequestSendEmailCommand.builder().sender(mockSender).emailType(EmailType.INTERN).recipients(Set.of(recipient1)).topic(EmailTopic.ACCOUNT_CREATED).persistable(true).build());
		
		assertEquals(Status.SENT_INTERN, emailAc.getValue().getStatus());
		
		verify(this.mockEmailExternalEventPublisher).publish(any());
		
	}
	
	/**
	* Test status for internal email from Candidate
	* @throws Exception
	*/
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Test
	void testHandleSendEmailCommand_CandidateRequest_intern() {
		
		final String id 		= "id1";
		final String firstname 	= "fn";
		final String surname 	= "sn";
		final String email 		= "email";
		
		ArgumentCaptor<Email> emailAc = ArgumentCaptor.forClass(Email.class);
		
		Email.EmailRecipient<UUID> recipient1 = new Email.EmailRecipient("two", "rec2", ContactType.RECRUITER);
		
		Mockito.when(this.mockSender.getContactType()).thenReturn(SenderType.CANDIDATE);
		Mockito.when(this.mockContactDao.getById(Mockito.any())).thenReturn(Optional.of(new Contact(id, ContactType.CANDIDATE, firstname, surname, email)));
		Mockito.when(this.mockContactDao.getById(Mockito.any())).thenReturn(Optional.of(new Contact("", ContactType.RECRUITER, "", "", "")));
		Mockito.doNothing().when(this.emailDaoMock).saveEmail(emailAc.capture());
		
		this.service.handleSendEmailCommand(RequestSendEmailCommand.builder().sender(mockSender).emailType(EmailType.INTERN).recipients(Set.of(recipient1)).topic(EmailTopic.ACCOUNT_CREATED).persistable(true).build());
		
		assertEquals(Status.SENT_INTERN, emailAc.getValue().getStatus());
		
		verify(this.mockEmailExternalEventPublisher).publish(any());
		
	}
	
}