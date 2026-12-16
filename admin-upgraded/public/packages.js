
var pagestatus = 0;
var paginationIndex = 0;
var tempcoll = [];
var orginalcollection = [];
var lastVisible;
var CropQuery = firebase.firestore().collection('Packages').orderBy('srno', 'asc');

document.getElementById('NoProduct').classList.remove('d-none');
document.getElementById('renderPackages').classList.add('d-none');

function renderCropManagementColletion() {

    pagestatus = 0;
    paginationIndex = 0;
    tempcoll = [];
    orginalcollection = [];
    lastVisible = null;

    CropQuery = firebase.firestore().collection('Packages').orderBy('srno', 'asc');

    CropQuery.get().then((querySnapshot) => {
        lastVisible = querySnapshot.docs[querySnapshot.size - 1];
        querySnapshot.forEach((doc) => {
            tempcoll.push({
                id: doc.id,
                ...doc.data()
            })
        })
    }).then(() => {
        console.log(tempcoll.length)
        if (tempcoll.length > 0) {
            document.getElementById('NoProduct').classList.add('d-none');
            document.getElementById('renderPackages').classList.remove('d-none');
            orginalcollection[pagestatus] = tempcoll;
            $("#renderPackages").empty();
            renderCropManagement(orginalcollection, pagestatus);

        } else {
            document.getElementById('NoProduct').classList.remove('d-none');
            document.getElementById('renderPackages').classList.add('d-none');
        }
    })
};
renderCropManagementColletion();

function renderCropManagement(originalCollection, pageStatus) {
    // Clear previous content
    originalCollection[pageStatus].forEach((data) => {
        // Append the card HTML to the renderPackages element
        $("#renderPackages").append(`
            <div class="col-12 col-sm-12 col-lg-12 col-xl-4 col-md-6 p-1" id="package-${data.id}">
                <div class="card border-1 shadow-none rounded-0" >
                    <div> 
                        <button class="btn btn-sm m-1 btn-success border-0 rounded-0 shadow-none" type="button" onclick="clickToEditPack('${data.id}')" >
                            <i class="fas fa-eye fa-sm"></i> Edit
                        </button> 
                    </div>
                    <div class="card-body">
                        <div class="text-center mb-4" style="line-height: 10px;" >
                            <h3 class="text-center text-drone-title">${data.packageName}</h3> 
                            <span>(${data.validityInDays} Days)</span>
                        </div>
                        <table class="table table-borderless">
                            <tr>
                                <th>Price</th>
                                <td>
                                    <div>
                                       <strong style="font-size: 15px;" class="mx-2" >&#8377; ${data.discountPrice}.00</strong>
                                       <span class="text-danger" style="font-weight: 500; text-decoration: line-through;" >( &#8377; ${data.packagePrice}.00 )</span>
                                    </div>
                                </td>
                            </tr>
                            <tr>
                                <th>Validity</th>
                                <td>${data.validity.toUpperCase()}</td>
                            </tr> 
                            <tr>
                                <th>Features</th>
                                <td>
                                    <div class="description-content">${data.packageFeatures}</div>
                                </td>
                            </tr>
                            <tr>
                                <th>Description</th>
                                <td><div class="description-content" >${data.packageDescription}</div></td>
                            </tr> 
                        </table>
                    </div>
                </div>
            </div>
        `);
    });
}



function nextPage() {
    CropQuery.startAfter(lastVisible).limit(2)
        .get().then((querySnapshot) => {
            if (querySnapshot.size === 0) {
                document.getElementById('NextBt').disabled = true;
                swal("There is no data is available");
                return;
            }
            else {
                paginationIndex++;
                pagestatus++;
                $("#renderPackages").empty();
                lastVisible = querySnapshot.docs[querySnapshot.size - 1];
                querySnapshot.forEach((doc) => {
                    tempcoll.push({
                        id: doc.id,
                        ...doc.data()
                    });
                })
                orginalcollection[pagestatus] = tempcoll;
                console.log(orginalcollection, pagestatus);
                renderCropManagement(orginalcollection, pagestatus)
            }
        });
}

function validityForPrice() {

    if (Number(document.getElementById('packagePrice').value) < Number(document.getElementById('packageDiscountPrice').value)) {
        alert("Please make it price in geater than discounted price");
        document.getElementById('packageDiscountPrice').value = '';
    }
}


var packageDocumentId = '';

function clickToEditPack(packDocId) {
    packageDocumentId = packDocId;
    console.log(packageDocumentId);
    $("#updatepackages").modal('show');

    var packageName = document.getElementById('packageName');
    var packagePrice = document.getElementById('packagePrice');
    var packageDiscountPrice = document.getElementById('packageDiscountPrice');
    var packageValidity = document.getElementById('packageValidity');
    var packageDays = document.getElementById('packageDays');
    var packageFeature = document.getElementById('packageFeature');
    var packageDesc = document.getElementById('packageDesc');


    firebase.firestore().collection('Packages').doc(packDocId).get().then((doc) => {
        if (doc.exists) {

            packageName.value = doc.data().packageName;
            packageDesc.value = doc.data().packageDescription;
            packageFeature.value = doc.data().packageFeatures;
            packageDays.value = doc.data().validityInDays;
            packageValidity.value = doc.data().validity;
            packagePrice.value = doc.data().packagePrice;
            packageDiscountPrice.value = doc.data().discountPrice;

        } else {
            console.log("No data founded")
        }
    }).catch((error) => {
        swal("Opps :-)", error.message, "warning")
    })
}

function clickToUpdateThePackage(btnid) {

    var packageName = document.getElementById('packageName');
    var packagePrice = document.getElementById('packagePrice');
    var packageDiscountPrice = document.getElementById('packageDiscountPrice');
    var packageValidity = document.getElementById('packageValidity');
    var packageDays = document.getElementById('packageDays');
    var packageFeature = document.getElementById('packageFeature');
    var packageDesc = document.getElementById('packageDesc');


    if (
        packageName.value !== '' &&
        packagePrice.value !== '' &&
        packageDiscountPrice.value !== '' &&
        packageValidity.value !== '' &&
        packageDays.value !== '' &&
        packageFeature.value !== '' &&
        packageDesc.value !== ''
    ) {
        document.querySelector('.update-error-name').classList.add('d-none');
        document.querySelector('.update-error-price').classList.add('d-none');
        document.querySelector('.update-error-dprice').classList.add('d-none');
        document.querySelector('.update-error-validity').classList.add('d-none');
        document.querySelector('.update-error-days').classList.add('d-none');
        document.querySelector('.update-error-feat').classList.add('d-none');
        document.querySelector('.update-error-desc').classList.add('d-none');

        document.getElementById(btnid).innerHTML = '<i class="fas fa-spinner fa-spin fa-sm" ></i> Updating.. ';

        firebase.firestore().collection('Packages').doc(packageDocumentId).update({
            packageName: packageName.value,
            packagePrice: packagePrice.value,
            discountPrice: packageDiscountPrice.value,
            validity: packageValidity.value,
            validityInDays: Number(packageDays.value),
            packageFeatures: packageFeature.value,
            packageDescription: packageDesc.value
        }).then(() => {
            $("#updatepackages").modal('hide');
            document.getElementById(btnid).innerHTML = 'Update';
            swal("Successfully..", "Package updated successfully..!", "success").then(() => {

                $(`#package-${packageDocumentId}`).html(` 
                    <div class="card border-1 shadow-none rounded-0">
                        <div> 
                            <button class="btn btn-sm m-1 btn-success border-0 rounded-0 shadow-none" type="button" onclick="clickToEditPack('${packageDocumentId}')" >
                                <i class="fas fa-eye fa-sm"></i> Edit
                            </button> 
                        </div>
                        <div class="card-body">
                            <div class="text-center mb-4" style="line-height: 10px;" >
                                <h3 class="text-center text-drone-title">${packageName.value}</h3> 
                                <span>(${packageDays.value} Days)</span>
                            </div>
                            <table class="table table-borderless">
                                <tr>
                                    <th>Price</th>
                                    <td>
                                        <div>
                                           <strong style="font-size: 15px;" class="mx-2" >&#8377; ${packageDiscountPrice.value}.00</strong>
                                           <span class="text-danger" style="font-weight: 500; text-decoration: line-through;" >( &#8377; ${packagePrice.value}.00 )</span>
                                        </div>
                                    </td>
                                </tr>
                                <tr>
                                    <th>Validity</th>
                                    <td>${packageValidity.value.toUpperCase()}</td>
                                </tr> 
                                <tr>
                                    <th>Features</th>
                                    <td>
                                        <div>${packageFeature.value}</div>
                                    </td>
                                </tr>
                                <tr>
                                    <th>Description</th>
                                    <td><div class="description-content" >${packageDesc.value}</div></td>
                                </tr>
                            </table>
                        </div>
                    </div>
                </div>
            `);
            })
        })

    } else {
        document.getElementById(btnid).innerHTML = 'Update';
        if (packageDesc.value === '') {
            document.querySelector('.update-error-desc').classList.remove('d-none');
        } else {
            document.querySelector('.update-error-desc').classList.add('d-none');
        }
        if (packageFeature.value === '') {
            document.querySelector('.update-error-feat').classList.remove('d-none');
        } else {
            document.querySelector('.update-error-feat').classList.add('d-none');
        }
        if (packageDays.value === '') {
            document.querySelector('.update-error-days').classList.remove('d-none');
        } else {
            document.querySelector('.update-error-days').classList.add('d-none');
        }
        if (packageValidity.value === '') {
            document.querySelector('.update-error-validity').classList.remove('d-none');
        } else {
            document.querySelector('.update-error-validity').classList.add('d-none');
        }
        if (packageDiscountPrice.value === '') {
            document.querySelector('.update-error-dprice').classList.remove('d-none');
        } else {
            document.querySelector('.update-error-dprice').classList.add('d-none');
        }
        if (packagePrice.value === '') {
            document.querySelector('.update-error-price').classList.remove('d-none');
        } else {
            document.querySelector('.update-error-price').classList.add('d-none');
        }
        if (packageName.value === '') {
            document.querySelector('.update-error-name').classList.remove('d-none');
        } else {
            document.querySelector('.update-error-name').classList.add('d-none');
        }
    }

}


