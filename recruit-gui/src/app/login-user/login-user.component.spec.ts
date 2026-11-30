import { ComponentFixture, TestBed } from '@angular/core/testing';	                               
import { LoginUserComponent } from './login-user.component';
import { TranslateModule} 					from '@ngx-translate/core';
import { provideHttpClient, withXhr } 				from '@angular/common/http';
import { provideHttpClientTesting } 		from '@angular/common/http/testing';
import { ReactiveFormsModule } from '@angular/forms';

describe('LoginUserComponent', () => {
  let component: LoginUserComponent;
  let fixture: ComponentFixture<LoginUserComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
		imports: [TranslateModule.forRoot(),ReactiveFormsModule],
      	declarations: [ LoginUserComponent ],
	  	providers: [ provideHttpClient(withXhr()), provideHttpClientTesting(), ],
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(LoginUserComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
