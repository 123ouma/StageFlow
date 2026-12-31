export type Role = 'ROLE_ADMIN' | 'ROLE_ENSEIGNANT' | 'ROLE_ETUDIANT';
export type Value = string | number | boolean | null;
export type Row = Record<string, Value>;
export interface Field { key:string; label:string; type:'text'|'email'|'number'|'date'|'datetime-local'|'url'|'textarea'|'password'|'select'|'ref'; options?:string[]; ref?:{resource:string;label:(r:Row)=>string}; requiredOnCreate?:boolean; required?:boolean; min?:number; max?:number; maxLength?:number; }
export interface Resource { key:string; title:string; roles:Role[]; writeRoles?:Role[]; fields?:Field[]; columns:Field[]; edit?:boolean; remove?:boolean; validate?:boolean; onlyCreate?:boolean; }
const A:Role='ROLE_ADMIN', E:Role='ROLE_ENSEIGNANT', T:Role='ROLE_ETUDIANT';
const f=(key:string,label:string,type:Field['type']='text',required=false,extra:Partial<Field>={}):Field=>({key,label,type,required,...extra});
const id=f('id','ID','number');
const stage=f('stageId','ID du stage','number',true,{min:1});
const nom=f('nom','Nom','text',true,{maxLength:50}), prenom=f('prenom','Prénom','text',true,{maxLength:50}), email=f('email','E-mail','email',true,{maxLength:254});
const matricule=f('matricule','Matricule','text',true,{maxLength:50}), specialite=f('specialite','Spécialité','text',true,{maxLength:100});
const filiere=f('filiere','Filière','text',true,{maxLength:100}), niveau=f('niveau','Niveau','text',true,{maxLength:50});
const motDePasse=f('motDePasse','Mot de passe','password',false,{maxLength:72,requiredOnCreate:true});
const stageFields=[f('sujet','Sujet','text',true,{maxLength:250}),f('description','Description','textarea',false,{maxLength:2000}),f('dateDebut','Début','date',true),f('dateFin','Fin','date',true),f('etudiantId','Étudiant','ref',true,{ref:{resource:'etudiants',label:r=>`${r['nom']??''} ${r['prenom']??''}`.trim()}}),f('entrepriseId','Entreprise','ref',true,{ref:{resource:'entreprises',label:r=>String(r['nom']??'')}}),f('statut','Statut','select',false,{options:['PLANIFIE','EN_COURS','TERMINE','ANNULE']})];
const entreprise=[f('nom','Entreprise','text',true,{maxLength:150}),f('adresse','Adresse','text',true,{maxLength:250}),f('email','E-mail','email',false,{maxLength:254}),f('telephone','Téléphone','text',false,{maxLength:40})];
const reunion=[stage,f('dateHeure','Date et heure','datetime-local',true),f('sujet','Sujet','text',true,{maxLength:200}),f('compteRendu','Compte rendu','textarea',false,{maxLength:3000})];
const observation=[stage,f('contenu','Observation','textarea',true,{maxLength:3000}),f('recommandation','Recommandation','textarea',false,{maxLength:3000})];
const progression=[stage,f('titre','Titre','text',true,{maxLength:200}),f('pourcentage','Avancement (%)','number',false,{min:0,max:100}),f('description','Description','textarea',true,{maxLength:3000})];
const livrable=[stage,f('titre','Titre','text',true,{maxLength:200}),f('lien','Lien HTTP(S)','url',false,{maxLength:2048}),f('description','Description','textarea',false,{maxLength:2000})];
export const RESOURCES: Resource[]=[
 {key:'etudiants',title:'Étudiants',roles:[A,E],writeRoles:[A],fields:[nom,prenom,email,matricule,filiere,niveau,motDePasse],columns:[id,nom,prenom,email,matricule,filiere,niveau],edit:true,remove:true},
 {key:'enseignants',title:'Enseignants',roles:[A],writeRoles:[A],fields:[nom,prenom,email,specialite,motDePasse],columns:[id,nom,prenom,email,specialite],edit:true,remove:true},
 {key:'entreprises',title:'Entreprises',roles:[A],writeRoles:[A],fields:entreprise,columns:[id,...entreprise],edit:true,remove:true},
 {key:'stages',title:'Stages',roles:[A,E,T],writeRoles:[A],fields:stageFields,edit:true,remove:true,columns:[id,f('sujet','Sujet'),f('etudiantNom','Étudiant'),f('enseignantNom','Encadrant'),f('entrepriseNom','Entreprise'),f('dateDebut','Début','date'),f('dateFin','Fin','date'),f('statut','Statut')]},
 {key:'affectations',title:'Affecter un encadrant',roles:[A],writeRoles:[A],fields:[f('stageId','Stage','ref',true,{ref:{resource:'stages',label:r=>`${r['sujet']??''} — ${r['etudiantNom']??''}`}}),f('enseignantId','Enseignant','ref',true,{ref:{resource:'enseignants',label:r=>`${r['nom']??''} ${r['prenom']??''}`.trim()}})],columns:[],onlyCreate:true},
 {key:'reunions',title:'Réunions',roles:[E,T],writeRoles:[E],fields:reunion,columns:[id,...reunion],edit:true,remove:true},
 {key:'observations',title:'Observations',roles:[E,T],writeRoles:[E],fields:observation,columns:[id,...observation]},
 {key:'progressions',title:'Progression',roles:[E,T],writeRoles:[T],fields:progression,columns:[id,...progression,f('statut','Statut')],edit:true,validate:true},
 {key:'demandes-interruption',title:'Demandes d’interruption',roles:[A,E,T],writeRoles:[T],fields:[stage,f('motif','Motif','textarea',true,{maxLength:3000})],columns:[id,stage,f('motif','Motif'),f('statut','Statut'),f('avisEnseignant','Avis'),f('decisionAdministrateur','Décision')]},
 {key:'livrables',title:'Livrables',roles:[E,T],writeRoles:[T],fields:livrable,columns:[id,...livrable],edit:true,remove:true}
];