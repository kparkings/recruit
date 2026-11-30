import { Component, ElementRef, OnInit, ViewChild, HostListener, ChangeDetectionStrategy } 	from '@angular/core';
import { ListingService }											from '../listing.service';
import { EmailService, EmailRequest }								from '../email.service';
import { Listing}													from './listing';
import { ActivatedRoute, Router } 									from '@angular/router';
import { UntypedFormGroup, UntypedFormControl,  }					from '@angular/forms';
import { RecruiterProfileService} 									from '../recruiter-profile.service';
import { RecruiterProfile }											from '../recruiter-profile/recruiter-profile';
import { ListingAlertAddRequest } 									from './listing-alert-add-request';
import { SelectableFunctionType } 									from '../shared-domain-object/function-type';
import { SelectableCountry } 										from '../shared-domain-object/country';
import { StaticDataService } 										from '../static-data.service';
import { HtmlOption } 												from '../html-option';
import { InfoItemBlock, InfoItemConfig, InfoItemRowKeyValue, InfoItemRowKeyValueFlag, InfoItemRowMultiValues, InfoItemRowSingleValue } 				from '../candidate-info-box/info-item';
import { TranslateService } 										from '@ngx-translate/core';
import { SupportedCountry } 										from '../supported-candidate';
import { CandidateServiceService } 									from '../candidate-service.service';
import { SearchStats } 												from '../search-stats';
import { SearchbarComponentListing }	 							from './searchbar/searchbar.component';
import { ListingSearchRequest }										from './../listing-search-request';
import { ViewportScroller } 										from '@angular/common';
import { ListingStatContactRequests }								from './../listing-stat-contact-requests'

@Component({
    selector: 'app-listing',
    templateUrl: './listing.component.html',
    styleUrls: ['./listing.component.css','./listing.component-mob.css'],
    changeDetection: ChangeDetectionStrategy.Eager,
    standalone: false
})
export class ListingComponent implements OnInit {

	@ViewChild('feedbackBox',  				{static:true}) 	feedbackDialogBox!:  ElementRef<HTMLDialogElement>;
	@ViewChild('publicityBox', 				{static:true}) 	publicityDialogBox!: ElementRef<HTMLDialogElement>;
	@ViewChild('listingAlertBox', 			{static:true}) 	listingAlertDialogBox!: ElementRef<HTMLDialogElement>;
	@ViewChild('applyForRoleBox', 			{static:true}) 	applyForRoleDialogBox!: ElementRef<HTMLDialogElement>;
	@ViewChild(SearchbarComponentListing) 					searchBar!:SearchbarComponentListing;
	
	public recruiterProfiles:Array<RecruiterProfile> 				= new Array<RecruiterProfile>();
	public recruiterProfile:RecruiterProfile 						= new RecruiterProfile();
	public selectableFunctionTypes:Array<SelectableFunctionType>	= new Array<SelectableFunctionType>();
	public selectableCountries:Array<SelectableCountry>				= new Array<SelectableCountry>();
	public createAlertStep:number 									= 0;
	public listingAlertConfirmDisabled:boolean 						= true;
	public infoItemConfig:InfoItemConfig 							= new InfoItemConfig();
	public supportedCountries:Array<SupportedCountry>				= new Array<SupportedCountry>();
	public contractTypeOptions:Array<HtmlOption> 					= new Array<HtmlOption>();
	public stats:SearchStats 										= new SearchStats();
	public activeView:string					= 'list';
	public searchBarCss 						= this.activeView === 'list' ? 'showChild' : 'hideChild';
	private	pageSize:number						= 20;
  	public	totalPages:number					= 0;
  	public	currentPage:number					= 0;

	public listings:Array<Listing>				= new Array<Listing>();
	public selectedListing:Listing				= new Listing();
	public contractTypeFilter					= '';
	public ageFilter							= 'ALL';

  	public curriculumFile!:File| any;

	public displayFilters:boolean				= false;
	public displayStatistics:boolean			= false;
	
	public isMobile:boolean = false;
	public mobileListingclass:string 				= '';
	public mobileListingclassPane:string 			= '';
	public mobileListingclassFilters:string 		= '';
	public mobileListingLeftPaneContainer:string 	= '';
	public mobileDescBody:string					= '';
	public mobileListingViewDiv:string				= '';
	public mobileButton:string						= '';	
	public postPublicityUrlCopiedTClipbard:boolean	= false;				
	
	showSendAlertBoxSuccess:boolean 		= false;
	showSendAlertBoxFailure:boolean 		= false;
	
  	constructor(private readonly listingService:ListingService, 
				private readonly emailService:EmailService, 
				private readonly _Activatedroute:ActivatedRoute, 
				private readonly scroller: ViewportScroller,
				private readonly recruiterProfileService:RecruiterProfileService,
				public 	readonly candidateService:CandidateServiceService,
				private readonly staticDataService:StaticDataService,
				private readonly translate:TranslateService,
				private readonly router:Router,) { 
		
		if (sessionStorage.getItem("userId")) {		
			this.recruiterProfileService.fetchRecruiterProfiles("RECRUITERS").subscribe(rps => {
				this.recruiterProfiles = rps
			});
		}
	
	}
	
	ngAfterViewChecked(): void {
		this.scrollToLastPost();
	}

  	ngOnInit(): void {
		
		var id = this._Activatedroute.snapshot.paramMap.get("id");
		
		if (id ) {

			let filters:ListingSearchRequest = new ListingSearchRequest();
			filters.listingId = id;
			this.listingService
				.fetchAllListings('created',"desc", 0, 1, filters)
				.subscribe(data => {
					let lis:Array<Listing> = data.content;
					if (lis[0]) {
						this.showListingDetails(lis[0]);
					}
				}, 
				err => {
					console.log("Error retrieving listings for all recruiters" + JSON.stringify(err));			
				});
					
			//END
	
		} else {
			//this.fetchListings("");
		}
  	
  		this.selectableFunctionTypes 	= this.staticDataService.fetchFunctionTypes().map(ft => new SelectableFunctionType(ft, false));
		this.selectableCountries 		= this.staticDataService.fetchCountries().map(c => new SelectableCountry(c, false));
		this.contractTypeOptions 		= this.getContractTypeOptions();
		this.supportedCountries 		= this.candidateService.getSupportedCountries();
		
		this.candidateService.fetchSearchStats().subscribe(stats => {
			this.stats = stats;
			this.stats.countryStats.sort((a,b) => b.percentageOfTotal - a.percentageOfTotal);
			this.stats.functionStats.sort((a,b) => b.percentageOfTotal - a.percentageOfTotal);
			
			this.highestCountryPerc = this.stats.countryStats[0].percentageOfTotal;
			this.highestFunctionPerc= this.stats.functionStats[0].percentageOfTotal;
			
			
		});
  	
  	}
	
	ngAfterViewInit(){
		this.searchBar.resetSearchFilters();
	}
	
	private listingContactStats:Array<ListingStatContactRequests> = new Array<ListingStatContactRequests>();
	
	public handleNewSearchRequest(newListings:Array<Listing>){
		
		this.listings = newListings;
		if (this.searchBar.signalResetOfSearch == true) {
			this.currentPage=0;
			this.pageYPos=0;
			this.searchBar.signalResetOfSearch=false;
		}
		
		let ids:Array<string> = Array.from(new Set(this.listings.map(l => ''+l.listingId)));
		
		this.listingService.getListingContactRequestStats(ids).subscribe(statResults => {
			statResults.forEach(stat => {
				this.listingContactStats.push(stat);	
			});
			
		});
		
	}
	
	/**
	* Returns the stats relating for contact requests for a given Listing
	*/
	public getContactRequestStatForListing(listingId:string):ListingStatContactRequests {
		
		let matchingStat:ListingStatContactRequests = this.listingContactStats.filter(s => s.listingId == listingId)[0];
		
		if (matchingStat) {
			return matchingStat;
		} else {
			return new ListingStatContactRequests(listingId, 777,777, 777);
		}
		
	}
	
	/**
	* Toggles whether or not a FunctionType has been selected by the User
	*/
	public toggleFunctionType(ft:SelectableFunctionType):void{
		
		let sft:SelectableFunctionType = this.selectableFunctionTypes.filter(ftItem => ftItem == ft)[0];
	
		sft.selected = !sft.selected;
	
	}
	
	/**
	* Toggoles whether or not a Country has been selected by the User
	*/
	public toggleCountry(ft:SelectableCountry):void{
		
		let sft:SelectableCountry = this.selectableCountries.filter(ftItem => ftItem == ft)[0];
	
		sft.selected = !sft.selected;
	
	}
	
	/**
	* Uploads the file for the Curriculum and stored 
	* it ready to be sent to the backend
	*/
  	public uploadCurriculumFile(event:any):void{
  
  		if (event.target.files.length <= 0) {
  			return;
  		}
  	
  		this.curriculumFile = event.target.files[0];
		
	}
	
	public handleClick(event:any):void{
		event.preventDefault();
	}
	
	/**
	* Form for job alert 
	*/
	public alertFormBean:UntypedFormGroup = new UntypedFormGroup({
		emailAddress: new UntypedFormControl(''),
			contractType: new UntypedFormControl('BOTH')
	});
	
	/**
	* Reset Form for jb alert 
	*/
	private resetAlertFormBean():void{
		
		this.alertFormBean = new UntypedFormGroup({
			emailAddress: new UntypedFormControl(''),
			contractType: new UntypedFormControl('BOTH')
		});
		
		this.createAlertStep = 0;
		this.selectableFunctionTypes 	= this.staticDataService.fetchFunctionTypes().map(ft => new SelectableFunctionType(ft, false));
		this.selectableCountries 		= this.staticDataService.fetchCountries().map(c => new SelectableCountry(c, false));
	}
	
	public emailRequestFormBean:UntypedFormGroup = new UntypedFormGroup({
     	email:			new UntypedFormControl(),
		name:			new UntypedFormControl(),
		message:		new UntypedFormControl(),
	});
	
	/**
	* Resets the form 
	*/
	private resetEmailRequestForm():void{
		this.emailRequestFormBean = new UntypedFormGroup({
     		email:			new UntypedFormControl(),
			name:			new UntypedFormControl(),
			message:		new UntypedFormControl(),
		});
		
		this.showSendAlertBoxSuccess 		= false;
		this.showSendAlertBoxFailure 		= false;
	
	}
	
	/**
	* Toggles Filters
	*/
	public toggleFilters():void{
		this.displayFilters = !this.displayFilters;
	
	}
	
	/**
	* Toggles Statistics
	*/
	public toggleStatistics():void{
		this.displayStatistics = !this.displayStatistics;
	
	}
	
	/**
	* Send an email request 
	*/
	public sendEmailRequest():void{
		
		let emailRequest:EmailRequest = new EmailRequest();
		
		emailRequest.attachment 	= this.curriculumFile;
		emailRequest.message 		= this.emailRequestFormBean.get('message')?.value; 
		emailRequest.senderEmail 	= this.emailRequestFormBean.get('email')?.value; 
		emailRequest.senderName 	= this.emailRequestFormBean.get('name')?.value; 
		
		this.hideApplyForRoleDialogBox();
		
		this.emailService.sendEmail(emailRequest, this.selectedListing.listingId, this.isCandidate()).subscribe(response =>{
			this.resetEmailRequestForm();
			this.curriculumFile = null;
			this.showSendAlertBoxSuccess 		= true;
			this.showSendAlertBoxFailure 		= false;
			this.feedbackDialogBox.nativeElement.showModal();
	    },err => {
			this.showSendAlertBoxSuccess 		= false;
			this.showSendAlertBoxFailure 		= true;
			this.feedbackDialogBox.nativeElement.showModal();
		});

	}
	
	/**
	* Whether or not to enable send email button. If missing 
	* info button must be disbled. 
	*/
	public enableSendEmail():boolean{
		
		if(this.isCandidate() && this.emailRequestFormBean.get('message')?.value) {
			return true;
		}
		
		if (!this.emailRequestFormBean.get('message')?.value) {
			return false;
		}
		
		if (!this.emailRequestFormBean.get('email')?.value) {
			return false;
		}
		
		if (!this.emailRequestFormBean.get('name')?.value) {
			return false;
		}
		
		return true;
	}
	
	private scrollListingId:string = "";
		
	scrollToLastPost() {
		if (this.activeView == "list" && this.scrollListingId !== "") {
			this.scroller.scrollToAnchor(this.scrollListingId);
			this.scrollListingId = "";
		} 
	}
		 
	/**
	* Switches to Add Listing view
	*/
	public showList():void{
		this.activeView 			= 'list';
		this.selectedListing		= new Listing();
		this.searchBarCss = this.activeView === 'list' ? 'showChild' : 'hideChild';
		this.router.navigate(["listing"]);
	}
	
	/**
	* Switches to Show Listing view
	*/
	public showListingDetails(selectedListing?:Listing):void{
	
		this.scrollListingId = ""+selectedListing?.listingId;
		
		this.activeView 			= 'show';
		this.searchBarCss = this.activeView === 'list' ? 'showChild' : 'hideChild';
		if (selectedListing) {
		
			this.recruiterProfile = this.recruiterProfiles.filter(p => p.recruiterId == selectedListing.ownerId)[0];
		
			this.infoItemConfig = new InfoItemConfig();
			this.infoItemConfig.setProfilePhoto(this.recruiterProfile?.profilePhoto?.imageBytes);
	
			//Recruiter Block
			let recruiterBlock:InfoItemBlock = new InfoItemBlock();
			recruiterBlock.setTitle(this.translate.instant('arenella-listing-recruiter-details'));//"Recruiter Details");
			recruiterBlock.addRow(new InfoItemRowKeyValue(this.translate.instant('arenella-listing-name'),selectedListing!.ownerName));
			recruiterBlock.addRow(new InfoItemRowKeyValue(this.translate.instant('arenella-listing-company'),selectedListing!.ownerCompany));
			this.infoItemConfig.addItem(recruiterBlock);
		
			//Location Block
			if (selectedListing!.country || selectedListing!.location) {
				let locationBlock:InfoItemBlock = new InfoItemBlock();
				locationBlock.setTitle(this.translate.instant('arenella-listing-location'));
				if	(selectedListing!.country) {
					locationBlock.addRow(new InfoItemRowKeyValueFlag(this.translate.instant('info-item-title-country'),"flag-icon-"+this.getCountryCode(selectedListing!.country)));
				}
				if	(selectedListing!.location) {
					locationBlock.addRow(new InfoItemRowKeyValue(this.translate.instant('arenella-listing-city'),selectedListing!.location));
				}
				this.infoItemConfig.addItem(locationBlock);
			}
		
			//Contract Block
			if (selectedListing!.type || selectedListing!.currency) {
				let currencyBlock:InfoItemBlock = new InfoItemBlock();
				currencyBlock.setTitle(this.translate.instant('arenella-listing-contract-information'));
				if	(selectedListing!.type) {
					currencyBlock.addRow(new InfoItemRowKeyValue(this.translate.instant('arenella-listing-contract-type'),this.getContractType(selectedListing!.type)));
				}
				if	(selectedListing!.currency && selectedListing!.rate && selectedListing!.rate != "0"  ) {
					currencyBlock.addRow(new InfoItemRowKeyValue(this.translate.instant('arenella-listing-reumeration'),selectedListing!.currency + " : " + selectedListing!.rate));
				}
				this.infoItemConfig.addItem(currencyBlock);
			}
		
			//Recruiter Block
			if(selectedListing!.yearsExperience && selectedListing!.yearsExperience != 0) {
				let experienceBlock:InfoItemBlock = new InfoItemBlock();
				experienceBlock.setTitle(this.translate.instant('arenella-listing-years-experience'));
				experienceBlock.addRow(new InfoItemRowSingleValue(selectedListing!.yearsExperience));
				this.infoItemConfig.addItem(experienceBlock);
			}
		
			//Languages Block
			if (selectedListing!.languages.length > 0) {
				let languagesBlock:InfoItemBlock = new InfoItemBlock();
				languagesBlock.setTitle(this.translate.instant('arenella-listing-language'));
				selectedListing!.languages.forEach(lang => {
					languagesBlock.addRow(new InfoItemRowSingleValue(this.translate.instant(lang)));
				});
				this.infoItemConfig.addItem(languagesBlock);
			}
		
			//Skills Block
			if ( selectedListing!.skills.length > 0) {
				let skillsBlock:InfoItemBlock = new InfoItemBlock();
				skillsBlock.setTitle(this.translate.instant('arenella-listing-skills'));
				
				let allSkills:Array<string> = new Array<string>();
				selectedListing!.skills.forEach(aSkill => {
					this.parseSkill(aSkill).forEach(s => {
						allSkills.push(s);
					})
				});
				
				allSkills.sort((one:string, two:string) => this.isGreater(one,two));
				
				skillsBlock.addRow(new InfoItemRowMultiValues(allSkills, "skill"));
				this.infoItemConfig.addItem(skillsBlock);
			}
			
			this.selectedListing	= selectedListing;	
			this.recruiterProfile = new RecruiterProfile();
			this.recruiterProfile = this.recruiterProfiles.filter(p => p.recruiterId == selectedListing.ownerId)[0];
	
			//Need to save last position and use navigate to before we can use this. But
			//it will allow users to use the back button
			this.registerListingViewedEvent();
			
			window.scroll({ 
      			top: 0, 
      			left: 0, 
      			behavior: 'auto' 
    		});


		}
		
	}
	
	/**
	* Comparator to sort Skills in descending creation time order 
	*/
	private isGreater(one:string, two:string):number{
		
		if(one > two){
			return 1;
		}
		
		if(one < two){
			return -1;
		}
		
		return 0;
	}
	
	/**
	* Takes an individual skill and if it contains , creates a new skill
	* for each value separated by the comma. Unfortunately Users are just 
	* pasting with commas so if they do we handle it here. 
	*/
	public parseSkill(rawSkill:string):Array<string> {
			
			let allSkills:Array<string> = new Array<string>();
			let skills:Array<string> 	= rawSkill.split(",");
			
			skills.forEach(skill => {
				skill = skill.trim();
				skill = skill.toLocaleLowerCase();
				
				if (!allSkills.includes(skill) && skill != '') {
					allSkills.push(skill.trim());	
				}	
			});
			
			return allSkills;
						
		}
	
	/**
	* Returns the code identifying the country
	* @param country - Country to get the country code for
	*/
	public getCountryCode(country:string):string{
		
		if (country == "EU_REMOTE") {
			return "eu";
		}
		
		if (country == "WORLD_REMOTE") {
			return "xx";
		}
		
		let supportedCountry =  this.supportedCountries.filter(c => c.name == country)[0];
		
		if (!supportedCountry) {
			return country;
		}
		
		return supportedCountry.iso2Code;
		
  	}
	
	/**
	* Returns size limited version
	*/
	public getFormattedJobTitle(title:string):string{
		
		if (title == null) {
			return "";
		}
		
		title = ""+title;
		title = title.replace("_"," ");
		title = title.replace("-"," ");
		return title.length< 35 ? title : title.substring(0,35) + "...";
	}
	
	public highestCountryPerc:number = 0;
	public highestFunctionPerc:number = 0;
	
	/**
	* Overloaded version
	*/
	public fetchListings(id:string):void{
		//this.searchBar.fetchListingsFull(id, false);
	}
	
	/**
	* Registers that a Listing has been viewed
	*/
	private registerListingViewedEvent():void {
		
		if (!this.isAuthenticatedAsAdmin()) {
			this.listingService.registerListingViewedEvent(this.selectedListing.listingId).subscribe();
		}
	}
	
	public getContractTypeOptions():Array<HtmlOption>{
		  
		let types:Array<HtmlOption> = new Array<HtmlOption>();
		  
		this.staticDataService.fetchContractTypes().forEach(contractType => {
			types.push(new HtmlOption(contractType.contractType,contractType.humanReadable));
		});
		  		  
		return types;
	}

	/**
	* Returns the code identifying the country
	* @param country - Country to get the country code for
	*/
	public getContractType(type:string):string{

		const matchingType = this.staticDataService.fetchContractTypes().filter(contractTypeObj => contractTypeObj.contractType == type)[0];
		
		return matchingType == null ? "NA" : matchingType.humanReadable;
		
  	}
	
	/**
	* Returns the appropriate css class to indicate if the filter 
	* is selected or not
	*/
	public getFilterTypeClass(contractType: string):string {
		if (this.contractTypeFilter === contractType) {
			return "active-filter";
		}
		
		return "inactive-filter";
	}
	
	/**
	* Returns the appropriate css class to indicate if the filter 
	* is selected or not
	*/
	public getPostAgeClass(option: string):string {
		
		if (this.ageFilter === option) {
			return "active-filter";
		}
		
		return "inactive-filter";
	}
	
	/**
  	* Returns whether the user has logged into the system 
  	*/
	public isLoggedIn():boolean{
		return sessionStorage.getItem('loggedIn') == 'true';
	}
	
	public getExternalUrl(id:string):string{
		
		let externalUrl = '';
		
		if (window.location.href.indexOf('listing') < 0){
			externalUrl = window.location.href + 'listing/' +  id;
		} else {
			externalUrl = window.location.href + '/' + id;
		}
		
		return externalUrl;
	}
	
	/**
  	* Whether or not the user has authenticated with the System 
  	*/
  	public isAuthenticated():boolean {
    	return sessionStorage.getItem('loggedIn') === 'true';
  	}

  	/**
  	* Whether or not the user has authenticated as an Admin user 
  	*/
  	public isAuthenticatedAsAdmin():boolean {
    	return sessionStorage.getItem('isAdmin') === 'true';
  	}
	
	/**
  	* Whether or not the user has authenticated as an Admin user 
  	*/
  	public isAuthenticatedAsRecruiter():boolean {
    	return sessionStorage.getItem('isRecruiter') === 'true';
  	}
  	
  	/**
  	* Whether or not the user has authenticated as an Candidate user 
  	*/
  	public isAuthenticatedAsCandidate():boolean {
    	return sessionStorage.getItem('isCandidate') === 'true';
  	}
  	
  	/**
	* Removes whitespace from skills 
	*/
  	public stripSkillWhitepace(skill:string):string{
		  return skill.replace(/ /g, "");
	  }
  	
	private pageYPos = 0;
	
	@HostListener('window:scroll', ['$event']) onWindowScroll(e:any) {
   	 
		let yPos = window.pageYOffset;

		if (yPos > this.pageYPos) {
			this.pageYPos = yPos + (this.isMobile ? 50 : 500); 
			this.currentPage = this.currentPage + 1;
			this.searchBar.fetchListingsFull("", false, this.currentPage, this.pageSize);
			
		}

  	}

	/**
	* Whether or not the Use is a Candidate
	*/
	public isCandidate():boolean{
		return sessionStorage.getItem('isCandidate') === 'true';
	}
	
	/**
	* Shows a popup with the details of the listing to 
	* post on other websites
	*/
	public showPublicity():void{
		this.postPublicityUrlCopiedTClipbard = false;
		this.publicityDialogBox.nativeElement.showModal();
	}
	
	/**
	* Shows a popup to allow Candiadtes to apply for a Role
	*/
	public showApplyForRoleDialogBox():void{
		this.applyForRoleDialogBox.nativeElement.showModal();
	}
	
	/**
	* Hides a popup to allow Candiadtes to apply for a Role
	*/
	public hideApplyForRoleDialogBox():void{
		this.applyForRoleDialogBox.nativeElement.close();
	}
	
	/**
	* Creates a new ListingAlert
	*/
	public createListingAlert():void{
		
		let alert:ListingAlertAddRequest = new ListingAlertAddRequest();
		
		alert.categories 	= this.selectableFunctionTypes.filter(c => c.selected == true).map(c => c.functionType.key);
		alert.countries 	= this.selectableCountries.filter(c => c.selected == true).map(c => c.country.key);
		alert.email		 	= this.alertFormBean.get('emailAddress')?.value;
		alert.contractType  = this.alertFormBean.get('contractType')?.value;
		
		this.listingService.createAlert(alert).subscribe(res => {
			this.resetAlertFormBean();
			this.createAlertStep = 4;
		});	
		
	}
	
	/**
	* Opens a dialog box to create a Listing Alert 
	*/
	public openCreateAlertDialog():void{
		this.resetAlertFormBean();
		this.listingAlertDialogBox.nativeElement.showModal();
	}
	
	public selectedFunctionTypeCss(ft:SelectableFunctionType):string{
		if(this.selectableFunctionTypes.filter(ftItem => ftItem == ft)[0].selected){
			return "listing-alert-option-selected";
		} else {
			return "";
		}
	}
	
	public selectedCountryCss(ft:SelectableCountry):string{
		if(this.selectableCountries.filter(ftItem => ftItem == ft)[0].selected){
			return "true";
		} else {
			return "false";
		}
	}
	
	public createListingAlertNextStep():void{
		this.createAlertStep = this.createAlertStep+1;
	}
	
	public createListingAlertLastStep():void{
		this.createAlertStep = this.createAlertStep-1;
	}
	
	public handleAlertEmailOnChange():void{
		
		let email:string = this.alertFormBean.get('emailAddress')?.value;
		
		if (email && email.length >= 6) {
			this.listingAlertConfirmDisabled = false;
		} else {
			this.listingAlertConfirmDisabled = true;
		}
	}
	
	/**
	* Returns the flag for a given country 
	*/
	public getCountryISO2Code(country:string):string{
		return this.staticDataService.getCountryISO2Code(country);
  	}
  	
  	/**
	* Copies url to Clipboard 
	*/
  	public copyURLToClipboard(url:string):void{
		this.postPublicityUrlCopiedTClipbard = true;
		navigator.clipboard.writeText('https://www.arenella-ict.com/listing/'+url);
	}
	
}