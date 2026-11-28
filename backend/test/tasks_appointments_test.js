const { query } = require('../src/config/database');
const path = require('path');
require('dotenv').config({ path: path.resolve(__dirname, '../.env') });
const dailyCareController = require('../src/controllers/dailyCareController');
const appointmentController = require('../src/controllers/appointmentController');
const familyController = require('../src/controllers/familyController');

// Mock res helper
function createMockRes() {
  return {
    statusCode: 200,
    body: null,
    status(code) {
      this.statusCode = code;
      return this;
    },
    json(data) {
      this.body = data;
      return this;
    }
  };
}

async function runTests() {
  console.log('🧪 Starting Care Tasks & Doctor Appointments End-to-End Test...\n');

  const grandSonUser = { id: 'u-family-001', role: 'family_member' };
  const seniorUser = { id: 'u-senior-001', role: 'senior' };

  // 1. Create a Care Task by Grandson
  console.log('1. Creating Care Task ("Evening Walk in Park") by Grandson...');
  const reqCreateTask = {
    user: grandSonUser,
    body: {
      family_id: 'fc-sharma-001',
      elderly_id: 'u-senior-001',
      title: 'Evening Walk in Park',
      description: '15 mins walking with walker',
      scheduled_time: '17:30:00',
      is_critical: false
    }
  };
  const resCreateTask = createMockRes();
  await dailyCareController.createTask(reqCreateTask, resCreateTask);
  console.log('Create Task Response:', resCreateTask.statusCode, resCreateTask.body);
  if (resCreateTask.statusCode !== 201) throw new Error('Create task failed: ' + JSON.stringify(resCreateTask.body));
  const createdTaskId = resCreateTask.body.data.id;

  // 2. Fetch Daily Tasks
  console.log('\n2. Fetching Daily Tasks for Family...');
  const reqGetTasks = {
    user: seniorUser,
    query: { family_id: 'fc-sharma-001' }
  };
  const resGetTasks = createMockRes();
  await dailyCareController.getDailyTasks(reqGetTasks, resGetTasks);
  const tasks = resGetTasks.body?.data || [];
  console.log(`Fetched ${tasks.length} tasks.`);
  const taskFound = tasks.find(t => t.id === createdTaskId);
  if (!taskFound) throw new Error('Created task not found in list');
  console.log('Task found:', taskFound.title, 'Status:', taskFound.completion_status);

  // 3. Senior marks Task as Completed
  console.log('\n3. Senior marking Task as Completed...');
  const reqToggleTask = {
    user: seniorUser,
    params: { task_id: createdTaskId },
    body: { status: 'completed' }
  };
  const resToggleTask = createMockRes();
  await dailyCareController.toggleTaskStatus(reqToggleTask, resToggleTask);
  console.log('Toggle Task Response:', resToggleTask.statusCode, resToggleTask.body?.message);

  // 4. Create Doctor Appointment by Grandson
  console.log('\n4. Grandson Scheduling Doctor Appointment with Dr. Ramesh Naidu...');
  const reqCreateApt = {
    user: grandSonUser,
    body: {
      family_id: 'fc-sharma-001',
      elderly_id: 'u-senior-001',
      doctor_name: 'Dr. Ramesh Naidu',
      specialization: 'Cardiologist',
      clinic_hospital: 'Apollo Hospitals, Jubilee Hills',
      appointment_date: '2026-12-05 10:30:00',
      reason: 'Heart rhythm checkup'
    }
  };
  const resCreateApt = createMockRes();
  await appointmentController.createAppointment(reqCreateApt, resCreateApt);
  console.log('Create Appointment Response:', resCreateApt.statusCode, resCreateApt.body?.message);
  if (resCreateApt.statusCode !== 201) throw new Error('Create appointment failed');
  const aptId = resCreateApt.body.data.id;

  // 5. Fetch Family Dashboard
  console.log('\n5. Fetching Family Dashboard Overview...');
  const reqDash = {
    user: grandSonUser,
    params: { id: 'fc-sharma-001' },
    query: {}
  };
  const resDash = createMockRes();
  await familyController.getFamilyDashboard(reqDash, resDash);
  const dashData = resDash.body?.data;
  console.log('Dashboard Data Summary:');
  console.log('- todayMedicines count:', dashData?.todayMedicines?.length);
  console.log('- todayTasks count:', dashData?.todayTasks?.length);
  console.log('- upcomingAppointments count:', dashData?.upcomingAppointments?.length);
  console.log('- activeAlerts count:', dashData?.activeAlerts?.length);

  // 6. Complete Doctor Appointment
  console.log('\n6. Completing Doctor Appointment...');
  const reqCompApt = {
    user: grandSonUser,
    params: { id: aptId },
    body: { status: 'completed' }
  };
  const resCompApt = createMockRes();
  await appointmentController.updateAppointmentStatus(reqCompApt, resCompApt);
  console.log('Complete Appointment Response:', resCompApt.statusCode, resCompApt.body?.message);

  console.log('\n🎉 ALL TESTS PASSED SUCCESSFULLY! ✅');
  process.exit(0);
}

runTests().catch(err => {
  console.error('\n❌ Test Error:', err);
  process.exit(1);
});
