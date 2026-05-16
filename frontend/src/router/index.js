import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/Dashboard.vue')
  },
  {
    path: '/candidates',
    name: 'Candidates',
    component: () => import('@/views/candidate/List.vue')
  },
  {
    path: '/candidates/add',
    name: 'AddCandidate',
    component: () => import('@/views/candidate/Form.vue')
  },
  {
    path: '/candidates/:id',
    name: 'CandidateDetail',
    component: () => import('@/views/candidate/Detail.vue')
  },
  {
    path: '/candidates/edit/:id',
    name: 'EditCandidate',
    component: () => import('@/views/candidate/Form.vue')
  },
  {
    path: '/interviewers',
    name: 'Interviewers',
    component: () => import('@/views/interviewer/List.vue')
  },
  {
    path: '/interviewers/add',
    name: 'AddInterviewer',
    component: () => import('@/views/interviewer/Form.vue')
  },
  {
    path: '/meeting-rooms',
    name: 'MeetingRooms',
    component: () => import('@/views/meetingRoom/List.vue')
  },
  {
    path: '/meeting-rooms/add',
    name: 'AddMeetingRoom',
    component: () => import('@/views/meetingRoom/Form.vue')
  },
  {
    path: '/positions',
    name: 'Positions',
    component: () => import('@/views/position/List.vue')
  },
  {
    path: '/positions/add',
    name: 'AddPosition',
    component: () => import('@/views/position/Form.vue')
  },
  {
    path: '/positions/:id/stages',
    name: 'PositionStages',
    component: () => import('@/views/position/Stages.vue')
  },
  {
    path: '/schedules',
    name: 'Schedules',
    component: () => import('@/views/schedule/List.vue')
  },
  {
    path: '/schedules/add',
    name: 'AddSchedule',
    component: () => import('@/views/schedule/Form.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
