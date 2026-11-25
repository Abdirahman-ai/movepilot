import { Component } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';
import { FormsModule } from '@angular/forms';
import { HttpClient, provideHttpClient } from '@angular/common/http';
interface Receipt {id:string; status:string}
@Component({selector:'app-root', standalone:true, imports:[FormsModule], templateUrl:'./app.html'})
class AppComponent {
  form={pickup:'',destination:'',movingDate:'',truckSize:'',name:'',email:'',phone:'',notes:''};
  sizes=['10 ft','15 ft','20 ft','26 ft','Not sure'];
  today=new Date().toLocaleDateString('en-CA');
  busy=false; error=''; receipt:Receipt|null=null;
  constructor(private http:HttpClient){}
  submit(){ if(this.busy)return; this.busy=true; this.error=''; this.http.post<Receipt>('/api/bookings',this.form).subscribe({next:r=>{this.receipt=r;this.busy=false;},error:e=>{this.error=e.status===400?'Please check your details and moving date.':'Unable to submit your request. Please try again.';this.busy=false;}}); }
}
bootstrapApplication(AppComponent,{providers:[provideHttpClient()]}).catch(console.error);
