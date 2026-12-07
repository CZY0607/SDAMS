Copy the .java files into your NetBeans package com.mycompany.assignment.
Run AdministratorFrame.main() to test (logs in as AD001 / admin123; MG001 / manager123).
Files: users.txt  ROLE|ID|name|contact|password|extra
       payments.txt  paymentID|registrationID|amount|date|method|status
       registrations.txt  registrationID|studentID|classID|bookingDate|status
Login: User u = service.findById(id); if (u != null && u.verifyPassword(pwd)) { new AdministratorFrame(service, u).setVisible(true); }
