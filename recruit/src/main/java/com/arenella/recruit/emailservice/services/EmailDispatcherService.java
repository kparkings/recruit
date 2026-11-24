package com.arenella.recruit.emailservice.services;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import jakarta.annotation.PostConstruct;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import com.arenella.recruit.adapters.events.InternalEmailSentEvent;
import com.arenella.recruit.emailservice.adapters.EmailExternalEventPublisher;
import com.arenella.recruit.emailservice.adapters.RequestSendEmailCommand;
import com.arenella.recruit.emailservice.beans.Contact;
import com.arenella.recruit.emailservice.beans.Email;
import com.arenella.recruit.emailservice.beans.Email.EmailRecipient;
import com.arenella.recruit.emailservice.beans.Email.EmailRecipient.ContactType;
import com.arenella.recruit.emailservice.beans.Email.EmailType;
import com.arenella.recruit.emailservice.beans.Email.Sender;
import com.arenella.recruit.emailservice.beans.Email.Sender.SenderType;
import com.arenella.recruit.emailservice.beans.Email.Status;
import com.arenella.recruit.emailservice.beans.EmailAttachment;
import com.arenella.recruit.emailservice.beans.EmailAttachment.FileType;
import com.arenella.recruit.emailservice.dao.ContactDao;
import com.arenella.recruit.emailservice.dao.EmailServiceDao;

/**
* Component responsible for sending Email
* @author K Parkings
*/
@Component
public class EmailDispatcherService {

	private final ScheduledExecutorService 	scheduler = Executors.newScheduledThreadPool(5);
	
	private final EmailExternalEventPublisher 	emailExternalEventPublisher;
	private final JavaMailSender 				sender;
	private final EmailServiceDao 				emailDao;
	private final ContactDao					contactDao;
	private final EmailTemplateFactory 			templateFacotry;
	
	/**
	* Constructir
	* @param emailExternalEventPublisher - Event Publisher
	* @param sender						 - Utility for sending actual email's
	* @param emailDao					 - Repository for interacting with Email's
	* @param contactDao					 - Repository for contacts
	* @param templateFacotry			 - Factory for interacting with email templates
	*/
	public EmailDispatcherService(EmailExternalEventPublisher emailExternalEventPublisher,
								  JavaMailSender 				sender, 
								  EmailServiceDao 				emailDao,
								  ContactDao					contactDao,
								  EmailTemplateFactory 			templateFacotry) {
		this.emailExternalEventPublisher 	= emailExternalEventPublisher;
		this.sender 						= sender;
		this.emailDao 						= emailDao;
		this.contactDao 					= contactDao;
		this.templateFacotry 				= templateFacotry;
	}
	
	/**
	* Loads any pending emails. Required for application restarts to no email's
	* are lost
	*/
	//TODO: [KP] In the situation where multiple instances of the service are started
	//           this will lead to the email's being sent multiple times. This will need 
	//			 to be resolved if the monolith is split into microservices.
	@PostConstruct
	public void init() {
		
		this.emailDao.fetchEmailsByStatus(Status.TO_OUTBOX).stream().forEach(email -> 
			this.dispatchEmail(email, this.emailDao)
		);

	}
	
	/**
	* Schedules the dispatching of an email to the Recipients
	* @param event - Contains details to construct email
	*/
	public void dispatchEmail(Email email, EmailServiceDao emailDao) {
		
		Runnable task = new Runnable(){

			@Override
			public void run() {
				
				try {
					dispatchEmailToRecipients(email);
					email.markSentExternal();
				}catch(Exception e) {
					email.markSentFailure();
				}
				
				if (email.isPersistable()) {
					emailDao.saveEmail(email);
				}
				
			}
		};
		
		scheduler.schedule(task, 0L, TimeUnit.MINUTES);
		
	}
	
	/**
	* Event handler for RequestSendEmailEvent
	* @param command - contains details of email to be sent
	*/
	public void handleSendEmailCommand(RequestSendEmailCommand command){
		try {
			
			
			Set<EmailRecipient<UUID>> recipients = new HashSet<>();
			
			recipients.addAll(command.getRecipients());
			
			Sender<?> 			sender 		= command.getSender();
			Map<String, Object> modelMap 	= command.getModel();
			
			if (sender.getContactType() == SenderType.CANDIDATE) {
				
				Optional<Contact> contact = this.contactDao.getById(command.getSender().getContactId());
				
				if (contact.isPresent()) {
					sender = new Sender<>(UUID.randomUUID(), contact.get().getId(), SenderType.CANDIDATE, contact.get().getEmail());
					modelMap = new HashMap<>(modelMap);
					modelMap.put("senderEmail", 		contact.get().getEmail());
					modelMap.put("senderName", 			contact.get().getFirstName());
					modelMap.put("senderSurname", 		contact.get().getSurname());
					modelMap.put("senderCandidateId", 	contact.get().getId());
				}
				
			}
			
			final Sender<?> 			finalizedSender = sender;
			final Map<String, Object> 	finalizedModel 	= modelMap;
			
			recipients.stream().forEach(r -> {
				
				Optional<Contact> 	recipientOpt 	= Optional.empty();
				
				if (r.getContactType() != ContactType.UNREGISTERED_USER) {
					recipientOpt = this.contactDao.getById(r.getContactId());
				}
				
				Map<String, Object> model 			= new HashMap<>(finalizedModel);
				
				
				//Ugly but just to see if there is an issue until I have time to design proper error handling
				if (r.getContactType() == ContactType.UNREGISTERED_USER) {
					r.setEmail(r.getContactId());
					//In this case we the email was provided so we don't want to fetch it 
				}
				else if (r.getContactType() == ContactType.EXTERNAL_CANDIDATE) {
					model.put("recipientName", r.getFirstName());
					model.put("externalCandidateId", r.getContactId());
				}
				else if (recipientOpt.isEmpty()) {
					r.setEmail("no-reply@arenella-ict.com");
					r.setFirstName("Failed for " + r.getId() + " " + r.getId());
					model.put("recipientName", "na");
				} else {
					r.setEmail(recipientOpt.get().getEmail());
					r.setFirstName(recipientOpt.get().getFirstName());
					
					model.put("recipientName", recipientOpt.get().getFirstName());
				
				}
		
				UUID emailId = UUID.randomUUID();
				
				Email email = Email
						.builder()
							.body(this.templateFacotry.fetchTemplate(command, model))
							.created(LocalDateTime.now())
							.emailType(command.getEmailType())
							.id(emailId)
							.recipients(recipients)
							.scheduledToBeSentAfter(LocalDateTime.now().minusDays(1))
							.sender(finalizedSender)
							.status(calculateStatus(command.getEmailType()))
							.title(command.getTitle())
							.persistable(command.isPersistable())
							.attachments(convertAttachments(command, emailId))
							.externalReference(command.getExternalReference().orElse(null))
						.build();
				
				if (email.isPersistable()) {
					this.emailDao.saveEmail(email);
				}
				
				if (command.getEmailType() == EmailType.EXTERN || command.getEmailType() == EmailType.SYSTEM_EXTERN) {
					dispatchEmail(email, this.emailDao);
				}
				
				if (email.getEmailType().equals(EmailType.INTERN)) {
					
					//TODO: 1. Set senderCanidateId when logged in
					//TODO: 2. Add created timestamp
					//TODO: 3. change DB script so two tasks are combined
					//TODO: 4. If not logged in split name id two. use "" if only one token after split
					//TODO: 5. ?? Also include message body
					//TODO: 6. Do we really need senderId. This is only to show the contact email for a listing. I think we can remove that logic. Then merge firstName and surname into just name.
					//TODO: 7. Add in logic to ensure only listing owner can add the campaignAssociation
					
					String senderFirstName 	= (String)finalizedModel.getOrDefault("senderFirstName", ""+command.getSender().getContactId());
					String senderSurname 	= (String)finalizedModel.getOrDefault("senderSurname", "");
					String senderEmail 		= (String)finalizedModel.getOrDefault("senderEmail", "");
					
					this.emailExternalEventPublisher.publish(InternalEmailSentEvent.builder().from(email,senderFirstName, senderSurname, senderEmail, command.getTopic()).build());
				}
				
			});
			
			
		
		}catch(Exception e) {
			e.printStackTrace();
		}
		
	}
	
	/**
	* Generated Attachments from the Command
	* @param command - Contains details of Attachments
	* @return EmailAttachment representation 
	*/
	private Set<EmailAttachment> convertAttachments(RequestSendEmailCommand command, UUID emailId){
		
		return command.getAttachments().stream().map(a -> 
			EmailAttachment
				.builder()
					.attachmentId(UUID.randomUUID())
					.emailId(emailId)
					.name(a.getName())
					.fileBytes(a.getFileBytes())
					.fileType(FileType.valueOf(a.getFileType()))
				.build()).collect(Collectors.toCollection(HashSet::new));
		
	}
	
	/**
	* Performs sending of an email
	* @param email - Email to send
	* @throws MessagingException
	*/
	private  void dispatchEmailToRecipients(Email email) throws MessagingException {

		if (email.getScheduledToBeSentAfter().isAfter(LocalDateTime.now())) {
			return;
		}
		
		MimeMessage 		mimeMessage = sender.createMimeMessage();
		MimeMessageHelper 	helper 		= new MimeMessageHelper(mimeMessage, "utf-8");
	
		String[] recipientEmails = email
				.getRecipients()
				.stream()
				.map(r -> r.getEmailAddress())
				.toArray(String[]::new);
		
		mimeMessage.setContent(email.getBody(), "text/html");
		helper.setFrom(email.getSender().getEmail());
		helper.setBcc(recipientEmails);
		helper.setSubject(email.getTitle());

		//Generate new Gmail app password
		//https://myaccount.google.com/apppasswords?pli=1&rapt=AEjHL4NqEwStxpG3_Ye_5ddjHxDQ3dQHBBfEvugdd_xfQypTdPbJVHxdTwCmRXgnA-u2Obox9J_8t7jTolfaS-dABUGw8gM5TD9NxDPq0st2Jm4jo--UIXc
		sender.send(mimeMessage);
		
	}
	
	/**
	* Generates an appropriate status for the new email based upon
	* the type of email
	* @param type - Type of email being send
	* @return Initial status to assign the type of email
	*/
	private static final Status calculateStatus(EmailType type) {
		return switch(type) {
			case INTERN, SYSTEM_INTERN -> Status.SENT_INTERN;
			default -> Status.TO_OUTBOX;
		};
	}
}