import { Component } from '@angular/core';

@Component({
  selector: 'app-sidebar',
  templateUrl: './sidebar.component.html',
  styleUrls: ['./sidebar.component.css']
})
export class SidebarComponent {
  
  menuItems = [
    { 
      name: 'Dashboard', 
      route: '/dashboard', 
      icon: 'fas fa-tachometer-alt' 
    },
    { 
      name: 'Patients', 
      route: '/patients', 
      icon: 'fas fa-user-injured' 
    },
    { 
      name: 'Appointments', 
      route: '/appointments', 
      icon: 'fas fa-calendar-check' 
    },
    { 
      name: 'Staff', 
      route: '/users', 
      icon: 'fas fa-user-md' 
    }
  ];

  constructor() { }
}
