import { Component, ChangeDetectionStrategy } from '@angular/core';

@Component({
  selector: 'app-features',
  templateUrl: './features.component.html',
  styleUrls: ['./features.component.css','./features.component-mob.css'],
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone:false
})
/**
* Feature to promote the features available to potential 
* clients before they register 
*/
export class FeaturesComponent {

}
