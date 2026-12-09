/*
 * **** BEGIN LICENSE BLOCK *****
 * Version: MPL 1.1/GPL 2.0/LGPL 2.1
 *
 * The contents of this file are subject to the Mozilla Public License Version
 * 1.1 (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 * http://www.mozilla.org/MPL/
 *
 * Software distributed under the License is distributed on an "AS IS" basis,
 * WITHOUT WARRANTY OF ANY KIND, either express or implied. See the License
 * for the specific language governing rights and limitations under the
 * License.
 *
 * The Original Code is part of dcm4che, an implementation of DICOM(TM) in
 * Java(TM), hosted at https://github.com/dcm4che.
 *
 * The Initial Developer of the Original Code is
 * J4Care.
 * Portions created by the Initial Developer are Copyright (C) 2015-2026
 * the Initial Developer. All Rights Reserved.
 *
 * Contributor(s):
 * See @authors listed below
 *
 * Alternatively, the contents of this file may be used under the terms of
 * either the GNU General Public License Version 2 or later (the "GPL"), or
 * the GNU Lesser General Public License Version 2.1 or later (the "LGPL"),
 * in which case the provisions of the GPL or the LGPL are applicable instead
 * of those above. If you wish to allow use of your version of this file only
 * under the terms of either the GPL or the LGPL, and not to allow others to
 * use your version of this file under the terms of the MPL, indicate your
 * decision by deleting the provisions above and replace them with the notice
 * and other provisions required by the GPL or the LGPL. If you do not delete
 * the provisions above, a recipient may use your version of this file under
 * the terms of any one of the MPL, the GPL or the LGPL.
 *
 * **** END LICENSE BLOCK *****
 */

package org.dcm4chee.arc.entity;

import org.hibernate.boot.model.FunctionContributions;
import org.hibernate.dialect.DatabaseVersion;
import org.hibernate.dialect.SQLServerDialect;
import org.hibernate.engine.jdbc.dialect.spi.DialectResolutionInfo;
import org.hibernate.query.sqm.produce.function.FunctionParameterType;
import org.hibernate.query.sqm.produce.function.StandardFunctionReturnTypeResolvers;

/**
 * SQL Server dialect where {@code upper()} returns the type of its argument instead of a plain String.
 * <p>
 * Case-insensitive matching (e.g. Patient Name, Study Description, Institution Name, Station Name)
 * compares {@code upper(column)} with the query value. With the plain String result type of the standard
 * dialect, the value is bound as VARCHAR, also for the nvarchar columns mapped as {@code <nationalized/>}
 * in orm-sqlserver.xml. With the JDBC driver property {@code sendStringParametersAsUnicode=false},
 * characters outside the code page of the database collation are then lost and the query does not match.
 * With the argument type, the value is bound as NVARCHAR for nvarchar columns and as VARCHAR for varchar
 * columns.
 * <p>
 * A dialect subclass is needed because the dialect registers its functions after all
 * {@code FunctionContributor}s. Only used for SQL Server (src/main/filters/sqlserver.properties).
 *
 * @since Dec 2026
 */
public class NationalizedSQLServerDialect extends SQLServerDialect {

    public NationalizedSQLServerDialect() {
    }

    public NationalizedSQLServerDialect(DatabaseVersion version) {
        super(version);
    }

    public NationalizedSQLServerDialect(DialectResolutionInfo info) {
        super(info);
    }

    @Override
    public void initializeFunctionRegistry(FunctionContributions functionContributions) {
        super.initializeFunctionRegistry(functionContributions);
        functionContributions.getFunctionRegistry().namedDescriptorBuilder("upper")
                .setExactArgumentCount(1)
                .setParameterTypes(FunctionParameterType.STRING)
                .setReturnTypeResolver(StandardFunctionReturnTypeResolvers.useArgType(1))
                .setArgumentListSignature("(STRING string)")
                .register();
    }
}
