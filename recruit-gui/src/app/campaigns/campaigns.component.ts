import { Component, ViewChild, ElementRef, Input, ChangeDetectionStrategy }																				from '@angular/core';
import { DomSanitizer, SafeResourceUrl } 																						from '@angular/platform-browser';
import { SelectionboxComponent} 																								from '../campaigns/selectionbox/selectionbox.component'
import { CampaingsService, Campaign, Role, Participation, Candidate, Note, Document, CampaignEmail, CampaignEmailAttachment}	from 'src/app/campaings.service';
import { UntypedFormControl, UntypedFormGroup } 																				from '@angular/forms';
import { AppComponent } 																										from 'src/app/app.component';
import { environment } 								      							  											from './../../environments/environment';
import { CandidateServiceService }																								from '../candidate-service.service';
import { SupportedCountry } 																									from '../supported-candidate';

@Component({
  selector: 'app-campaigns',
  templateUrl: './campaigns.component.html',
  styleUrl: './campaigns.component.css',
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone:false
})
export class CampaignsComponent {
	
	@ViewChild(SelectionboxComponent) 								public selectionBox!:SelectionboxComponent;
	@ViewChild('confirmDelete', 				{static:true})		public confirmDeleteBox!: ElementRef<HTMLDialogElement>;
	@ViewChild('addNote', 						{static:true})		public addNoteBox!: ElementRef<HTMLDialogElement>;
	@ViewChild('addCandidateNote', 				{static:true})		public addCandidateNoteBox!: ElementRef<HTMLDialogElement>;
	@ViewChild('addDocument', 					{static:true})		public addDocumentBox!: ElementRef<HTMLDialogElement>;
	@ViewChild('addParticipant',				{static:true }) 	public participantDialogBox!: ElementRef<HTMLDialogElement>;
	@ViewChild('massMessageBox',				{static:true}) 		public massMessageBox!: ElementRef<HTMLDialogElement>;
	@ViewChild('addExternalCandidateBox', 		{static:true}) 		public addExternalCandidateBox!: ElementRef<HTMLDialogElement>;
	@ViewChild('externalCandidateMessageBox', 	{static:true}) 		public externalCandidateMessageBox!: ElementRef<HTMLDialogElement>;
	@ViewChild('groupSelectionBox', 			{static:true}) 		public groupSelectionBox!: ElementRef<HTMLDialogElement>;
	@ViewChild('emailBox', 						{static:true}) 		public emailBox!: ElementRef<HTMLDialogElement>;
	
	@Input() 	trustedResourceUrl: 	SafeResourceUrl;
	
	public campaign:Campaign | undefined;
	public role:Role | undefined;
	public note:Note | undefined;
	public document:Document | undefined;
	public externalCandidate:Candidate | undefined;
	public errMshActive:boolean 						= false
	public participation:Participation | undefined;
	public showParticipants:boolean 					= false;
	public showNotes:boolean 							= false;
	public showEmails:boolean 							= false;
	public showDocuments:boolean 						= false;
	public showCandidates:boolean 						= false;
	public editNote:boolean								=false;
	public uploadedDocument:File | undefined;
	public uploadedExternalCandidateCV:File | undefined;
	public showInlineCVView:boolean 					= false;
	public wrappedCandidates:Array<SelectableCandidate> = new Array<SelectableCandidate>();
	public countries:Array<SupportedCountry> 			= new Array<SupportedCountry>();
		
	
	/**
	* Constructor
	* @oaram campaignService - Services and Domain objects for Campaigns 
	* @param appComponent	 - Ref to main app component
	*/
	public constructor(private readonly campaignService:CampaingsService,private readonly appComponent:AppComponent, readonly sanitizer:DomSanitizer, private readonly candidateService: 			CandidateServiceService,) {
		this.trustedResourceUrl = this.sanitizer.bypassSecurityTrustResourceUrl('');
		this.countries 			= this.candidateService.getSupportedCountries();
	}
	
	public newParticipantForm:UntypedFormGroup = new UntypedFormGroup({
		userId: 		new UntypedFormControl(),
		role: 			new UntypedFormControl(),
	});
	
	public addNoteForm:UntypedFormGroup = new UntypedFormGroup({
		title: new UntypedFormControl(),
		text: new UntypedFormControl(),
	});
	
	public addDocumentForm:UntypedFormGroup = new UntypedFormGroup({
		title: new UntypedFormControl(),
	});
		
	public addMassMessageForm:UntypedFormGroup = new UntypedFormGroup({
		message: new UntypedFormControl(),
	})
	
	public externalMessageForm:UntypedFormGroup = new UntypedFormGroup({
			message: new UntypedFormControl(),
		})
	
	public newExternalCandidateForm:UntypedFormGroup = new UntypedFormGroup({
		firstName: new UntypedFormControl(),
		surname: new UntypedFormControl(),
		countryCode: new UntypedFormControl(),
		jobTitle: new UntypedFormControl(),
		email: new UntypedFormControl(),
	});
	
	public candidateNoteForm:UntypedFormGroup = new UntypedFormGroup({
		notes: new UntypedFormControl(),
	});	
	
	/**
	* When a new Campaign is selected an event is emmited. This is the 
	* handler for that emitted event 
 	*/
	public handleCampaignSelectedEmitterEvent(campaign:Campaign):void{
		this.campaign = campaign;
		
		this.campaign.emails.sort((one:CampaignEmail, two:CampaignEmail) => this.isGreaterEmail(one,two));
		
		this.showParticipants = false;
		this.getWrappedCandidates(campaign.candidates);
	}

	/**
	* Comparator to sort Emails in descending creation time order 
	*/
	private isGreaterEmail(one:CampaignEmail, two:CampaignEmail):number{
		
		let oneVal:Date = one.created;
		let twoVal:Date = two.created;
						
		
		if(oneVal > twoVal){
			return 1;
		}
		
		if (oneVal < twoVal){
			return -1;
		}
		
		return 0;
	}
	
	
	/**
	* Returns the Notes for the selcted Role 
	*/
	public getRoleLevelNotes():Array<Note>{
		
		if (this.role == undefined){
			return new Array<Note>();
		}
		
		return this.role.notes?.filter(n => n.candidateId == undefined);
	}
	
	/**
	* When a new Role is selected an event is emmited. This is the 
	* handler for that emitted event 
	*/
	public handleRoleSelectedEmitterEvent(role:Role):void{
		this.role = role;
		this.showParticipants = false;
		this.getWrappedCandidates(role.candidates);
	}
	
	/**
	* Shows the confirm Delete box 
	*/
	public showConfirmDeleteModal():void {
		this.confirmDeleteBox.nativeElement.showModal();
	}
	
	/**
	* Shows the addNote  box 
	*/
	public showAddNotModal():void {
		
		this.addNoteForm = new UntypedFormGroup({
			title: new UntypedFormControl(),
			text: new UntypedFormControl(),
		});
		this.note = undefined;
		this.addNoteBox.nativeElement.showModal();
	}
	
	/**
	* Shows the addDocument  box 
	*/
	public showAddDocumentModal():void {
		this.addDocumentForm = new UntypedFormGroup({
			title: new UntypedFormControl(),
		});
		this.document = undefined;
		this.addDocumentBox.nativeElement.showModal();
	}
	
	/**
	* Shows the addNote  box 
	*/
	public showNote(note:Note):void {
		this.note = note;
		this.editNote = false;
		this.addNoteBox.nativeElement.showModal();
	}
	
	/**
	* Based on the selected Campaigin Role returns the Note for the selected
	* Candidate. Remember a Candidate can appear in multiple Campaigins and Roles 
	*/
	public getCandidateNote(candidateId:string):Note | undefined {
		
		let note:Note|undefined;
				
		if (this.role) {
			note = this.role.notes?.filter(n => n.candidateId == candidateId)[0];
		} else {
			note = this.campaign?.notes?.filter(n => n.roleId == undefined && n.candidateId == candidateId)[0];
		}
		
		return note;
				
	}
	
	/**
	* Shows the CandidateNote  box 
	*/
	public showCandidateNote(candidate:SelectableCandidate):void {
		this.candidateToUpdateForNotes = candidate; 
		
		let note:Note|undefined = this.getCandidateNote(candidate.candidate.id);
		
		if (note != undefined) {
			this.candidateNoteForm.get("notes")?.setValue(note.text);
		}
		
		this.addCandidateNoteBox.nativeElement.showModal();

	}
	
	/**
	* Shows the addNote  box 
	*/
	public showDocument(document:Document |undefined):void {
		
		if (document == undefined) {
			return;
		}
		
		this.document = document;
		let url = environment.backendUrl + 'campaign/document/'+document.id; 
		this.trustedResourceUrl = this.sanitizer.bypassSecurityTrustResourceUrl(url);
		this.showInlineCVView = true;
	}
	
	public currentEmail:CampaignEmail | undefined;
	
	public showEmail(email:CampaignEmail):void{
		this.currentEmail = email;
		this.emailBox.nativeElement.showModal();
		
		if (this.campaign == undefined) {
			return;
		}
		
		this.campaignService.markEmailAsRead(this.campaign.id,this.role?.id, email.id).subscribe(res => {
			this.selectionBox.refreshCampaign();
		});
	}
	
	/**
	* Closes the addNote  box 
	*/
	public closeAddNotModal():void {
		this.addNoteBox.nativeElement.close();
	}
	
	/**
	* Closes the adddExternalCandidate  box 
	*/
	public closeAddExternalCandidateModal():void {
		this.addExternalCandidateBox.nativeElement.close();
	}
	
	/**
	* Closes the groupSelectionBox  
	*/
	public closeCandidateGroupSelectionBox():void{
		this.groupSelectionBox.nativeElement.close();
	}
	
	/**
	* Closes the emailBox  
	*/
	public closeEmailBox():void{
		this.currentEmail = undefined;
		this.emailBox.nativeElement.close();
	}
	
	/**
	* Closes the externalCandidateMessage  box 
	*/
	public closeExternalMessageBox():void{
		this.externalCandidateMessageBox.nativeElement.close();
	}
	
	/**
	* Closes the addDocument  box 
	*/
	public closeAddDocumentModal():void {
		this.addDocumentBox.nativeElement.close();
	}
	
	/**
	* Closes the Inline document view 
	*/		
	public closeDocument():void{
		this.showInlineCVView = false;
	}
	
	/**
	* Deletes the current document 
	*/
	public deleteDocument():void{
		
		if (!this.document){
			return;
		}
		
		this.campaignService.deleteDocument(this.document.id).subscribe(res => {
			this.closeDocument();
			this.selectionBox.refreshCampaign();
		});
	}
	
	
	/**
	* Adds external candidate
	*/
	public handleAddExternalCandidate():void{
		
		if (this.campaign == undefined) {
			return;
		}
		
		let firstName:string	= this.newExternalCandidateForm.get("firstName")?.value;
		let surname:string		= this.newExternalCandidateForm.get("surname")?.value;
		let countryCode:string	= this.newExternalCandidateForm.get("countryCode")?.value;
		let jobTitle:string		= this.newExternalCandidateForm.get("jobTitle")?.value;
		let email:string		= this.newExternalCandidateForm.get("email")?.value;
		let curriculumDocument  = this.uploadedExternalCandidateCV;
										
		if (this.role == undefined) {
			this.campaignService.addExternalCandidateToCampaign(this.campaign.id,firstName,surname,countryCode,jobTitle, email, curriculumDocument).subscribe(res => {
				this.closeAddExternalCandidateModal();
				this.selectionBox.refreshCampaign();
			});
		} else {
			this.campaignService.addExternalCandidateToRole(this.campaign.id,this.role?.id,firstName,surname,countryCode,jobTitle,email, curriculumDocument).subscribe(res => {
				this.closeAddExternalCandidateModal();	
				this.selectionBox.refreshCampaign();		
			});
		}
		
	}
	
	
	
	public candidateToUpdateForGroup:SelectableCandidate | undefined;
	public candidateToUpdateForNotes:SelectableCandidate | undefined;
	
	/**
	* Sets the Candiadte whose Group is being changed. This is the version where a single 
	* Candidate is being updated and not a multiple selected update of the group 
	*/
	public showCandidateGroupSelectionBoxSingle(candidate:SelectableCandidate):void {
		this.candidateToUpdateForGroup = candidate;
		this.showCandidateGroupSelectionBox();
	}
	
	/**
	* Updates the selected candidates groups 
	*/
	public updateGroup(groupId:string):void{
		
		let roleId  			= this.role ? this.role.id : undefined;
		
		if (!this.campaign || !this.campaign.id) {
			return;
		}
		
		if (this.candidateToUpdateForGroup) {
			this.campaignService.updateGroupsForCampaign([this.candidateToUpdateForGroup.candidate.id], this.campaign.id, roleId, groupId).subscribe(res => {
						this.closeCandidateGroupSelectionBox();
						this.selectionBox.refreshCampaign();	
						this.candidateToUpdateForGroup = undefined;
					});
		} else {
			let selectedCandidatesids:Array<string> = this.wrappedCandidates.filter(wc => wc.selected == true).map(wc => wc.candidate.id);
			this.campaignService.updateGroupsForCampaign(selectedCandidatesids, this.campaign.id, roleId, groupId).subscribe(res => {
				this.closeCandidateGroupSelectionBox();
				this.selectionBox.refreshCampaign();	
				this.candidateToUpdateForGroup = undefined;
			});	
		}
		
	}
	
	/**
	* Sends email to external candidate 
	*/
	public handleMessageExternalCandidate():void{
		
		let message:string		= ""+this.externalMessageForm.get("message")?.value;
		let ids:Array<string> 	= new Array<string>();
		let roleId  			= this.role ? this.role.id : undefined;
		
		if (this.campaign == undefined || this.externalCandidate == undefined) {
			return;
		}
				
		ids.push(this.externalCandidate.id);
		
		this.campaignService.messageExternalCandidates(this.campaign.id, roleId, ids , message).subscribe(response => {
			this.closeExternalMessageBox();
		});
		
	}
	
	/**
	* Adds a new Note
	*/
	public handleAddNote():void{
		
		let title:string 				= this.addNoteForm.get("title")?.value;
		let text:string 				= this.addNoteForm.get("text")?.value;
		let roleId:string | undefined	= this.role !== undefined ? this.role.id : undefined;
		
		this.campaignService.addNote(''+this.campaign?.id, roleId, title, text).subscribe(res => {
			this.closeAddNotModal();	
			this.selectionBox.refreshCampaign();
		});
	}
	
	/**
	* Deletes the currently selected Campaign 
	*/
	private deleteCampaign():void{
		this.campaignService.deleteCampaign(''+this.campaign?.id).subscribe(result => {
			this.selectionBox.listCampaigns();
			this.confirmDeleteBox.nativeElement.close();
		});
	}

	/**
	* Deletes the currently selected Role 
	*/
	private deleteRole():void{
		this.campaignService.deleteRole(''+this.campaign?.id, ''+this.role?.id).subscribe(result => {
			this.selectionBox.listCampaigns();
			this.confirmDeleteBox.nativeElement.close();
		});		
	}
	
	/**
	* Closes the confirm delete box 
	*/
	public handleCancelDelete():void{
		this.confirmDeleteBox.nativeElement.close();
	}
	
	/**
	* Deletes the currently selected Campaign or Role 
	*/
	public handleConfirmDelete():void{
		
		if (this.role == undefined) {
			this.deleteCampaign();
		} else {
			this.deleteRole();
		}
		
	}
	
	/**
	* Opens dialog box to add a Participant to a Campaign 
	* or Role 
	*/
	public showAddParticipantBox():void{
		this.errMshActive = false;
		this.participantDialogBox.nativeElement.showModal();
	}
	
	/**
	* Open the Mass message box
	*/
	public showMassMessageBox():void{
		this.errMshActive = false;
		this.massMessageBox.nativeElement.showModal();
	}
	
	/**
	* Open the External Candiadte  message box
	*/
	public showExternalCandidateMessageBox(candidate:Candidate):void{
		this.externalCandidate = candidate;
		this.errMshActive = false;
		this.externalCandidateMessageBox.nativeElement.showModal();
	}
	
	/**
	* Opens the candidate group selection popup 
	*/
	public showCandidateGroupSelectionBox():void{
		this.groupSelectionBox.nativeElement.showModal();
	}
	
	/**
	* Opens dialogue box to add new external candidate.
	*/
	public showAddExternalCandidateBox():void{
		this.errMshActive = false;
		this.uploadedExternalCandidateCV = undefined;
		this.newExternalCandidateForm = new UntypedFormGroup({
				firstName: new UntypedFormControl(),
				surname: new UntypedFormControl(),
				countryCode: new UntypedFormControl(),
				jobTitle: new UntypedFormControl(),
				email: new UntypedFormControl(),
			});
		this.addExternalCandidateBox.nativeElement.showModal();
	}
	
	/**
	* Closes the Add Participant dialog box 
	*/
	public handleCancelAddParticipant():void{
		this.participantDialogBox.nativeElement.close();
	}
	
	/**
	* Closes the massMessageBox box 
	*/
	public handleCancelMassMessageBox():void{
		this.massMessageBox.nativeElement.close();
	}
	
	/**
	* Closes the addExternalCandidateBox  
	*/
	public handleCancelAddExternalCandidateBox():void{
		this.addExternalCandidateBox.nativeElement.close();
	}
		
	
	
	/**
	* Returns Participations for the current Campaign. Exludes Role level 
	* Participations
	*/
	public getCampaignLevelParticipation():Array<Participation>{
		
		
		if (this.campaign) {
			return this.campaign?.participations.filter(p => p.roleId == undefined);	
		}
		
		return new Array<Participation>();
		
	}
	
	/**
	* Returns Participations for the current Campaign. Exludes Role level 
	* Participations
	*/
	public getCampaignLevelEmails():Array<CampaignEmail>{
		
		
		if (this.campaign) {
			return this.campaign?.emails.filter(p => p.roleId == undefined);	
		}
		
		return new Array<CampaignEmail>();
		
	}
	
	/**
	* Returns Notes for the current Campaign. Exludes Role level 
	* Participations
	*/
	public getCampaignLevelNotes():Array<Note>{
		
		
		if (this.campaign) {
			return this.campaign?.notes.filter(n => n.roleId == undefined && n.candidateId == undefined);	
		}
		
		return new Array<Note>();
		
	}
	
	/**
	* Sets the current Participation that has been selected or de-selects it in the case 
	* the Participation was already selected
	*/
	public selectParticipation(participation:Participation):void{
		if (this.participation == participation) {
			this.participation = undefined;
		} else {
			this.participation = participation;
		}
	}
	
	/**
	* Returns the correct CSS class to highlight the Participation in the view if it 
	* has been selected
	*/
	public getSelectedParticipantCSSClass(participation:Participation):string{
		if (this.participation == undefined) {
			return "";
		}
		
		if(this.participation === participation) {
			return "participant-selected";
		}
		
		return"";
		
	}
	
	/**
	* Handles the request to create a new Document
	*/
	public handleAddDocument():void{
		
		let role:string 				= this.role ? ''+this.role?.id : '';
		let title:string 				= this.addDocumentForm.get("title")?.value;
		let type:string 				= 'PDF';
		
		if (!this.uploadedDocument){
		 return;
		}
		
		this.campaignService.addDocument( ''+this.campaign?.id, role,
			title,
			type,
			this.uploadedDocument).subscribe(res => {
				this.closeAddDocumentModal();
				this.selectionBox.refreshCampaign();
			}, err => {
				this.errMshActive = true;
			});
		
	}
	
	/**
	* Uploads the file for the Document and stores 
	* it ready to be sent to the backend
	*/
	public uploadDocumentFile(event:any):void{

		if (event.target.files.length <= 0) {
			return;
		}
	
		this.uploadedDocument = event.target.files[0];
		
	}
	
	/**
	* Uploads the file for the External Candidate CV Document and stores 
	* it ready to be sent to the backend
	*/
	public uploadExternalCandidateCVocumentFile(event:any):void{

		if (event.target.files.length <= 0) {
			return;
		}
	
		this.uploadedExternalCandidateCV = event.target.files[0];
		
	}
	
	/**
	* Handles the request to create a new Participant
	*/
	public handleAddParticipant():void{
		
		let userId:string 				= this.newParticipantForm.get("userId")?.value;
		let participationType:string 	= this.newParticipantForm.get("role")?.value;
		let role:string 				= this.role ? ''+this.role?.id : '';
		this.errMshActive 				= false;
			
		this.campaignService.addParticipation(userId, ''+this.campaign?.id, role, participationType)
			.subscribe(res => {
				this.newParticipantForm = new UntypedFormGroup({
						userId: 		new UntypedFormControl(),
						role: 			new UntypedFormControl(),
					});
				this.handleCancelAddParticipant();
				this.selectionBox.refreshCampaign();
		
			
			}, err => {
				this.errMshActive = true;
			});
		
	}
	
	/**
	* Sends request to delete Participation
	*/
	public deleteParticipation():void{
		if (this.participation !== undefined) {
			this.campaignService.deleteParticipation(this.participation.participationId).subscribe(res => {
				this.selectionBox.refreshCampaign();

			});
		}
	}

	/**
	* Sends request to delete Candidate
	*/
	public deleteCandidates():void{
		
		this.wrappedCandidates.forEach(c => console.log(c.candidate.id + " " + c.selected));
		
		if (this.campaign == undefined) {
			return;
		}
		
		if (this.role == undefined) {
			this.wrappedCandidates.filter(c => c.selected).forEach(c => {
				if (this.campaign){
					this.campaignService.deleteCandidateFromCampaign(this.campaign.id, c.candidate.id).subscribe(res => {
						this.selectionBox.refreshCampaign();
					});	
				}
			});
		} else {
			this.wrappedCandidates.filter(c => c.selected).forEach(c => {
				if (this.campaign && this.role){
					this.campaignService.deleteCandidateFromRole(this.campaign.id, this.role.id, c.candidate.id).subscribe(res => {
						this.selectionBox.refreshCampaign();
					});
				}
			});
		}
	
	}
	
	/**
	* Sends message to multiple recipeints
	*/
	public messageCandidates():void{

		let message:string = ''+this.addMassMessageForm.get("message")?.value;
		let ids:Array<string> 	= this.wrappedCandidates.filter(c => c.selected && c.candidate.type == 'EXTERNAL').map(wc => wc.candidate.id);
		let roleId  			= this.role ? this.role.id : undefined;
			
		if (this.campaign == undefined) {
			return;
		}
					
		//Message Registered candidates via IM
		this.campaignService.sendMultiRecipientMessage(this.wrappedCandidates.filter(c => c.selected && c.candidate.type == 'INTERNAL').map(wc => wc.candidate.id), message).subscribe( res => {
			this.selectionBox.refreshCampaign();
		});
		
		//Message external candiadtes via email
		this.campaignService.messageExternalCandidates(this.campaign.id, roleId, ids , message).subscribe(response => {
			this.closeExternalMessageBox();
		});
		
		this.handleCancelMassMessageBox();
	}
	
	/**
	* Sends request to delete Candidate
	*/
	public deleteNote():void{
		
		if (this.note == undefined) {
			return;
		}
		
		this.campaignService.deleteNote(this.note.id).subscribe(res => {
			this.closeAddNotModal();	
			this.selectionBox.refreshCampaign();
		});
		
	}
	
	/**
	* Toggles between view and edit mode
	*/
	public toggleEditNote():void{	

		if (this.note == undefined) {
			return;
		}
		
		this.addNoteForm.get("title")?.setValue(this.note.title);
		this.addNoteForm.get("text")?.setValue(this.note.text);
				
		this.editNote = !this.editNote;
	}
	
	/**
	* Sends request to delete Candidate
	*/
	public updateNote():void{
		
		if (this.note == undefined) {
			return;
		}
		
		let title:string 				= this.addNoteForm.get("title")?.value;
		let text:string 				= this.addNoteForm.get("text")?.value;
						
		this.campaignService.updateNote(this.note.id, title, text).subscribe(res => {
			this.closeAddNotModal();	
			this.selectionBox.refreshCampaign();
		});
		
	}
		
	public currentUserAdminForSelectedObject():boolean {
		
		let currentUser = sessionStorage.getItem("userId");
		
		if (this.role) {
			
			if (this.role.participations.filter(p => p.type == "ADMIN" && p.contact.contactId == currentUser).length > 0){
				return true;
			} 
			
		} else if (this.campaign && this.campaign.participations.filter(p => p.type == "ADMIN" && p.contact.contactId == currentUser).length > 0){
			return true;	
		}	
		
		return false;
	}
	
	/**
	* Opens Chat session with the owner of the Chat 
	*/
	public openChat(candidate:Candidate):void{
		this.appComponent.privateChat.showContactsItemView();
		this.appComponent.privateChat.openChat(candidate.id);	
		
		setTimeout(() => {
			this.selectionBox.refreshCampaign();
			this.appComponent.refreschUnreadNotifications();
		}, 5000);
		
		
	}
	
	/**
	* Toggles the display of the Participants section on the view
	*/
	public toggleShowParticipants():void{
		this.showParticipants = !this.showParticipants;
	}
	
	/**
	* Toggles the display of the Emails section on the view
	*/
	public toggleShowEmails():void{
		this.showEmails = !this.showEmails;
	}
	
	/**
	* Toggles the display of the Candidates section on the view
	*/
	public toggleShowCandidates():void{
		this.showCandidates = !this.showCandidates;
	}
	
	/**
	* Toggles the display of the Notes section on the view
	*/
	public toggleShowNotes():void{
		this.showNotes = !this.showNotes;
	}
	
	/**
	* Toggles the display of the Documents section on the view
	*/
	public toggleShowDocuments():void{
		this.showDocuments = !this.showDocuments;
	}
	
	/**
	* Extracts the Candidates and applies a wrapper for the UI to allow candidates to 
	* be selected/de-selected
	* @param candidates - Candidates to be wrapped
	*/
	public getWrappedCandidates(candidates:Array<Candidate>):void{
		
		this.wrappedCandidates = candidates.map(c => new SelectableCandidate(c));
		
		this.wrappedCandidates.sort((one:SelectableCandidate, two:SelectableCandidate) => this.isGreater(one,two));
		
	}

	/**
	* Comparator to sort Notifications in descending creation time order 
	*/
	private isGreater(one:SelectableCandidate, two:SelectableCandidate):number{
		
		//let oneVal:string = one.candidate.firstName+one.candidate.surname;
		//let twoVal:string = two.candidate.firstName+two.candidate.surname;
		let oneVal:string = one.candidate.group + '-' + one.candidate.firstName+one.candidate.surname;
		let twoVal:string = two.candidate.group + '-' + two.candidate.firstName+two.candidate.surname;
						
		
		if(oneVal > twoVal){
			return 1;
		}
		
		if (oneVal < twoVal){
			return -1;
		}
		
		return 0;
	}
	
	/**
	* Selects all Candidates
	*/
	public selectAllCandidates():void{
		this.wrappedCandidates.forEach(c => c.selected = true);
		this.candidateToUpdateForGroup = undefined;
	}
	
	/**
	* De-selects all Candidates
	*/
	public deselectAllCandidates():void{
		this.wrappedCandidates.forEach(c => c.selected = false);
		this.candidateToUpdateForGroup = undefined;
	}
	
	/**
	* Tgooles Select option for selected Candidate
	* @param candidate - Candidate to toggle select for
	*/
	public toggleCandidateSelect(candidate:SelectableCandidate):void{
		candidate.selected = !candidate.selected;
		this.candidateToUpdateForGroup = undefined;
	}
	
	/**
	* Returns the name of a Particpation shortened to ens 
	*/
	public getParticipationNameFormatted(participation:Participation):string{
		
		const maxLength:number = 20;
		
		if (!participation) {
			return "";
		}
			 
		const name = participation.contact.firstName + ' ' + participation.contact.surname;
		
		if (name.length < maxLength) {
			return name;
		} else {
			return name.substring(0,maxLength-1)+"...";
		}
	}
	
	/**
	* Returns if present the current Email's attachment 
	*/
	public getAttachment():CampaignEmailAttachment{
		
		if (this.currentEmail == undefined) {
			return new CampaignEmailAttachment("","","");
		}
		
		if (this.currentEmail.attachments.length == 0 ) {
			return new CampaignEmailAttachment("","","");
		}
		
		return this.currentEmail.attachments[0];
		
	}
	
	public getExternalCandidateCV(candidateId:string):Document | undefined{
		
		if (this.role == undefined) {
			if(this.campaign?.documents.filter(d => d.candidateId == candidateId).length == 1) {
				return this.campaign.documents.filter(d => d.candidateId == candidateId)[0];
			} else {
				return undefined;
			}
		} else {
			if(this.role?.documents.filter(d => d.candidateId == candidateId).length == 1) {
				return this.role.documents.filter(d => d.candidateId == candidateId)[0];
			} else {
				return undefined;
			}
		}
		
		
		
	}
	
	/**
	* Triggers download of the current email's attachment 
	*/
	public downloadEmailAttachment():string{
		
		if (this.currentEmail == undefined) {
			return '';
		}
		
		if (this.campaign == undefined) {
			return '';
		}
				
		if (this.currentEmail.attachments.length == 0 ) {
			return '';
		}
		
		let roleId = undefined;
		
		if(this.role) {
			roleId = this.role.id;
		}
			
		let backendUrl:string = environment.backendUrl +'campaign/hasAccess';
			
		if (roleId){
			backendUrl =  environment.backendUrl +'campaign/'+this.campaign.id+'/role/'+roleId+'/email/'+this.currentEmail.id+'/attachment/'+this.currentEmail.attachments[0].attachmentId;
		} else {
			backendUrl =  environment.backendUrl +'campaign/'+this.campaign.id+'/email/'+this.currentEmail.id+'/attachment/'+this.currentEmail.attachments[0].attachmentId;
		}
				
		return backendUrl;
		
	}
	
	/**
	* Updates the notes for the candidate 
	*/
	public updateCandidateNote():void{
		
		//if (this.campaign == undefined) {
		//	return;
		//}
				
		//let roleId = undefined;
				
		//if (this.role) {
		//	roleId = this.role.id;
		//}
		
		if (this.candidateToUpdateForNotes == undefined) {
			return;
		}
				
		let text = this.candidateNoteForm.get("notes")?.value;
		
		let note:Note | undefined = this.getCandidateNote(this.candidateToUpdateForNotes.candidate.id);
		
		if(note == undefined){
			return;
		}
		
		this.campaignService.updateNote(note.id, 'note', text).subscribe(res => {
			this.selectionBox.refreshCampaign();
			this.addCandidateNoteBox.nativeElement.close();
		});
		
	}
	
}



/**
* UI specific wrapper to allow candidates to be selected / de-selected 
*/
export class SelectableCandidate{
	
	public candidate:Candidate;
	public selected:boolean = false;
	
	constructor(candidate:Candidate){
		this.candidate = candidate;
	}		
	
}