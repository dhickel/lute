<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="harbor-settlement-slips" columns="0" tilewidth="277" tileheight="201" tilecount="2">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-berth-dory-slip" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-berth-dory-slip.png" width="104" height="113" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="66" y="60" width="38" height="47">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="53" y="65" width="11" height="8">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-berth-net-boat" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-berth-net-boat.png" width="277" height="201" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="100" y="130" width="166" height="41">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="5" y="141" width="11" height="8">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
