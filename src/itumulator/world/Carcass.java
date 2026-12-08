package itumulator.world;

public class Carcass implements NonBlocking{

}
//spawnCarcass(); Opret ådsler, som placeres på kortet når input filerne beskriver dette.

//addCarcass(); Når dyr dør nu, skal de efterlade et ådsel. Ådsler kan spises ligesom dyr kunne
//tidligere, dog afhænger mængden af ’kød’ af hvor stort dyret der døde er. Således
//spises dyr ikke direkte længere når det slås ihjel, i stedet spises ådslet. Alle dyr som er
//kødædende spiser ådsler.

//removeCarcass(); Ådsler bliver dårligere med tiden og nedbrydes helt – selvom det ikke er spist
//op (altså forsvinder det)! Det forsvinder naturligvis også hvis det hele er spist.

//spawnFungi();Udover at ådsler nedbrydes, så hjælper svampene1 til. Således kan der opstå
//svampe I et ådsel2
//. Dette kan ikke ses på selve kortet, men svampen lever I selve ådslet.
//Når ådslet er nedbrudt (og forsvinder), kan den ses som en svamp placeret på kortet,
//der hvor ådslet lå3
//. For at læse inputfilerne skal du sikre dig, at et ådsel kan indlæses
//med svamp.

//fungiLifeSpawn(); Svampe kan kun overleve, hvis der er andre ådsler den kan sprede sig til i
//nærheden. Er dette ikke tilfældet, vil svampen også dø efter lidt tid. Desto større ådslet
//er, desto længere vil svampen leve efter ådslet er væk. Da svampen kan udsende
//sporer, kan den række lidt længere end kun de omkringliggende pladser