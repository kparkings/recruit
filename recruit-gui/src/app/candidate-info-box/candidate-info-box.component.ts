import { Component, EventEmitter, Input, Output, ChangeDetectionStrategy } 	from '@angular/core';
import { InfoItemConfig } 							from './info-item';
import { AppComponent } 							from 'src/app/app.component';
import { PrivateMessagingService } 					from '../private-messaging.service';

@Component({
  selector: 'app-candidate-info-box',
  standalone: false,
  templateUrl: './candidate-info-box.component.html',
  changeDetection: ChangeDetectionStrategy.Eager,
  styleUrls: ['./candidate-info-box.component.css','./candidate-info-box.component-mob.css']
})
export class CandidateInfoBoxComponent {

	@Input()  config:InfoItemConfig 	= new InfoItemConfig();
	@Input()  candidateId:string 		= '';
	@Output() openContactBoxEvent 		= new EventEmitter<string>();

	/**
	* Constructor
 	*/	
	public constructor(private appComponent:AppComponent, private readonly chatService:PrivateMessagingService){
	
	}
	
	public openContatBox() {
    	this.openContactBoxEvent.emit('openContactDialogBox');
  	}
	
	public openChat():void{
		this.appComponent.privateChat.openChat(this.candidateId);	
	}
	
}