package com.arenella.recruit.campaigns.controllers;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.arenella.recruit.campaigns.beans.CampaignEmail;
import com.arenella.recruit.campaigns.beans.CandidateGroup;
import com.arenella.recruit.campaigns.beans.Contact;
import com.arenella.recruit.campaigns.beans.IMNotification;
import com.arenella.recruit.campaigns.beans.Role;

/**
* API Outbound represenation of a Role 
*/
public class RoleAPIOutbound {

	private UUID 							id;
	private String 							name;
	private String 							description;
	private Set<CandidateAPIOutbound>		candidates		= new LinkedHashSet<>();
	private Set<ParticipationAPIOutbound> 	participations	= new LinkedHashSet<>(); 
	private Set<NoteAPIOutbound> 			notes			= new LinkedHashSet<>();
	private Set<AppointmentAPIOutbound> 	appointments	= new LinkedHashSet<>();
	private Set<DocumentAPIOutbound> 		documents		= new LinkedHashSet<>();
	private Set<CampaignEmailAPIOutbound> 	emails			= new LinkedHashSet<>();
	private boolean hasUnreadNotifications;

	/**
	* Constructor based upon a Builder
	* @param builder - Contains initialization values
	*/
	public RoleAPIOutbound(RoleAPIOutboundBuilder builder) {
		
		this.id 			= builder.id;
		this.name 			= builder.name;
		this.description 	= builder.description;
		this.candidates.clear();
		this.participations.clear(); 
		this.notes.clear();
		this.appointments.clear();
		this.documents.clear();
		this.emails.clear();
		
		this.candidates.addAll(builder.candidates);
		this.participations.addAll(builder.participations); 
		this.notes.addAll(builder.notes);
		this.appointments.addAll(builder.appointments);
		this.documents.addAll(builder.documents);
		this.emails.addAll(builder.emails);
		
		this.hasUnreadNotifications = builder.hasUnreadNotifications;
		
	}
	
	/**
	* Returns the unique Id of the Campaign 
	* @return unite identifier
	*/
	public UUID getId(){
		return this.id;
	}
	
	/**
	* Returns the name of the Role
	* @return name of the Role
	*/
	public String getName(){
		return this.name;
	}
	
	/**
	* Returns a description of the Role
	* @return
	*/
	public String getDescription(){
		return this.description;
	}

	/**
	* Returns Campaign level Candidates. 
	* @return
	*/
	public Set<CandidateAPIOutbound> getCandidates(){
		return this.candidates;
	} 
	
	/**
	* Returns a collection of Participation in the Role
	* @return Participations
	*/
	public Set<ParticipationAPIOutbound> getParticipations(){
		return this.participations;
	} 
	
	/**
	* Returns Notes associated with the Role
	* @return Notes
	*/
	public Set<NoteAPIOutbound> getNotes(){
		return this.notes;
	}
	
	/**
	* Returns Appointments associated with the Role
	* @return Appointments
	*/
	public Set<AppointmentAPIOutbound> getAppointments(){
		return this.appointments;
	}
	
	/**
	* Returns documents associated with the Role
	* @return documents
	*/
	public Set<DocumentAPIOutbound> getDocuments(){
		return this.documents;
	}
	
	/**
	* Returns email's associated with the Role
	* @return email's
	*/
	public Set<CampaignEmailAPIOutbound> getEmails(){
		return this.emails;
	}
	
	/**
	* Returns whether there are unread notification for at least one 
	* Candidate associated with the Role
	* @return if there are unread notification
	*/
	public boolean getHasUnreadNotifications() {
		return this.hasUnreadNotifications;
	}
	
	/**
	* Returns a Builder for the Class
	* @return Builder
	*/
	public static RoleAPIOutboundBuilder builder() {
		return new RoleAPIOutboundBuilder();
	}
	
	/**
	* Builder for the Class
	*/
	public static class RoleAPIOutboundBuilder {
		
		private UUID 							id;
		private String 							name;
		private String 							description;
		private Set<CandidateAPIOutbound>		candidates		= new LinkedHashSet<>();
		private Set<ParticipationAPIOutbound> 	participations	= new LinkedHashSet<>(); 
		private Set<NoteAPIOutbound> 			notes			= new LinkedHashSet<>();
		private Set<AppointmentAPIOutbound> 	appointments	= new LinkedHashSet<>();
		private Set<DocumentAPIOutbound> 		documents		= new LinkedHashSet<>();
		private Set<CampaignEmailAPIOutbound> 	emails			= new LinkedHashSet<>();
		private boolean hasUnreadNotifications;

		/**
		* Populates the Builder with values from the Domain objects
		* @param campaign - Domain representation of the Campaign
		* @param contacts - Collection of all Contacts referenced in the Campaigns Participations
		* @return Builder
		*/
		public RoleAPIOutboundBuilder from(Role role, Set<Contact> contacts, Set<IMNotification> imNotifications, Set<CandidateGroup> candidateGroups, Set<CampaignEmail> campaignEmails) {
			
			this.id 			= role.getId();
			this.name 			= role.getName();
			this.description 	= role.getDescription();
			
			role.getParticipations().stream().forEach(participation -> 
				this.participations.add(ParticipationAPIOutbound.builder().from(participation, contacts.stream().filter(c -> c.id().equals(participation.getContactId())).findFirst().orElseThrow()).build())
			);
			
			imNotifications.stream().filter(n -> n.getRoleId().isPresent() && n.getRoleId().get().equals(this.id)).findAny().ifPresent(_ -> this.hasUnreadNotifications = true);
			
			if (!hasUnreadNotifications) {
				this.hasUnreadNotifications = !campaignEmails.stream().filter(e -> !e.getRoleId().isEmpty() && e.getRoleId().get().equals(role.getId()) && !e.isReadByAtLeastOneUser()).collect(Collectors.toSet()).isEmpty();
			}
			
			Set<CandidateGroup> candidateGroupsForRole = candidateGroups.stream().filter(cg -> cg.getRoleId().isPresent() && cg.getRoleId().get().equals(role.getId())).collect(Collectors.toSet());
			this.candidates.addAll(role.getCandidates().stream().map(c -> CandidateAPIOutbound.builder().from(c, imNotifications, true, candidateGroupsForRole).build()).collect(Collectors.toCollection(LinkedHashSet::new)));
			this.notes.addAll(role.getNotes().stream().map(n -> NoteAPIOutbound.builder().from(n).build()).collect(Collectors.toCollection(LinkedHashSet::new)));
			this.appointments.addAll(role.getAppointments().stream().map(a -> AppointmentAPIOutbound.builder().from(a).build()).collect(Collectors.toCollection(LinkedHashSet::new)));
			this.documents.addAll(role.getDocuments().stream().map(d -> DocumentAPIOutbound.builder().from(d).build()).collect(Collectors.toCollection(LinkedHashSet::new)));
			this.emails.addAll(campaignEmails.stream().filter(e -> e.getRoleId().isPresent() && e.getRoleId().get().equals(this.id)).map(e -> CampaignEmailAPIOutbound.builder().from(e).build()).collect(Collectors.toSet()));
			
			return this;
		}
		
		/**
		* Returns a new Initialized instance of the Class
		* @return Initialized instance
		*/
		public RoleAPIOutbound build() {
			return new RoleAPIOutbound(this);
		}
		
	}
	
}
