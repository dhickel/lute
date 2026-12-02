<?xml version="1.0" encoding="UTF-8"?>
<tileset version="1.10" name="vault-reliquary" tilewidth="48" tileheight="88" tilecount="5" columns="0" objectalignment="bottomleft">
 <grid orientation="orthogonal" width="32" height="32" />
 <tile id="2" type="PhysicObject">
  <properties>
   <property name="atlasKey" value="vault-pillar" />
   <property name="reserveImage" type="bool" value="true" />
   <property name="spacingPx" type="int" value="5" />
  </properties>
  <image source=".art/four-realms-v2/vault-pillar.png" width="48" height="88" />
  <objectgroup>
   <object id="1" name="plinth" x="9" y="68" width="28" height="11" />
  </objectgroup>
 </tile>
 <tile id="5" type="PhysicObject">
  <properties>
   <property name="atlasKey" value="vault-brazier" />
   <property name="reserveImage" type="bool" value="true" />
   <property name="spacingPx" type="int" value="4" />
  </properties>
  <image source=".art/four-realms-v2/vault-brazier.png" width="32" height="64" />
  <objectgroup>
   <object id="1" name="foot" x="10" y="43" width="12" height="9" />
  </objectgroup>
 </tile>
 <tile id="8" type="PhysicObject">
  <properties>
   <property name="atlasKey" value="vault-lectern" />
   <property name="reserveImage" type="bool" value="true" />
   <property name="spacingPx" type="int" value="4" />
  </properties>
  <image source=".art/four-realms-v2/vault-lectern.png" width="32" height="52" />
  <objectgroup>
   <object id="1" name="legs" x="5" y="28" width="20" height="17" />
  </objectgroup>
 </tile>
 <tile id="11">
  <properties>
   <property name="reserveImage" type="bool" value="false" />
   <property name="spacingPx" type="int" value="2" />
  </properties>
  <image source=".art/four-realms-v2/vault-discarded-books.png" width="32" height="32" />
 </tile>
 <tile id="14">
  <properties>
   <property name="reserveImage" type="bool" value="false" />
   <property name="spacingPx" type="int" value="2" />
  </properties>
  <image source=".art/four-realms-v2/vault-earthenware.png" width="32" height="32" />
 </tile>
</tileset>
