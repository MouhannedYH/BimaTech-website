import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule } from '@angular/common/http'; // ✅ Importé
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { LoginComponent } from './pages/login/login.component';
import { DashboardComponent } from './pages/dashboard/dashboard.component';
import { ApplicationsComponent } from './pages/applications/applications.component';
import { FormsModule } from '@angular/forms';
import { AddEditJobOfferComponent } from './pages/add-edit-job-offer/add-edit-job-offer.component';
import { HTTP_INTERCEPTORS } from '@angular/common/http';
import { TokenInterceptor } from './interceptors/token.interceptor';
import { SocialLoginModule, SocialAuthServiceConfig, GoogleLoginProvider } from '@abacritt/angularx-social-login';
import { ReactiveFormsModule } from '@angular/forms';
import { ToastrModule } from 'ngx-toastr';
import { JobOffersListComponent } from './pages/job-offers-list/job-offers-list.component';
import { Pipe, PipeTransform } from '@angular/core';

@NgModule({
  declarations: [
    AppComponent,
    LoginComponent,
    DashboardComponent,
    ApplicationsComponent,
    AddEditJobOfferComponent,
    JobOffersListComponent
    
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    FormsModule,
    ReactiveFormsModule,
    HttpClientModule, // ✅ AJOUT ICI
    BrowserAnimationsModule,
    SocialLoginModule,
    ToastrModule.forRoot()
    // facultatif selon si tu utilises Angular Material
  ],
  providers: [
    {
       provide: 'SocialAuthServiceConfig',
      useValue: {
        autoLogin: false,
        providers: [
          {
            id: GoogleLoginProvider.PROVIDER_ID,
            provider: new GoogleLoginProvider(
              '608183994693-ob6sqdevp1mao4jm84f1i9gs9i6voe4a.apps.googleusercontent.com' // Ton client_id Google
            )
          }
        ],
        onError: (err: any) => {
          console.error('Erreur Auth Google:', err);
        }
      } as SocialAuthServiceConfig,
    },
    {
      provide: HTTP_INTERCEPTORS,
      useClass: TokenInterceptor,
      multi: true
    }
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
